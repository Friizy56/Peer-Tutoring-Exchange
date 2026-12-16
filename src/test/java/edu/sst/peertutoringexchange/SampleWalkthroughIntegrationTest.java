package edu.sst.peertutoringexchange;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Walks through the sample from the brief: create Asha Rao and her "Java collections practice"
 * listing, find each record by tag, then retrieve the listing through its owner.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SampleWalkthroughIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sampleWalkthrough() throws Exception {
        String tutorJson = mockMvc.perform(post("/api/tutors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Asha Rao", "contactEmail": "asha@example.test",
                                 "bio": "Teaches Java to beginners", "subjectTags": ["java"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        Number tutorId = JsonPath.read(tutorJson, "$.id");

        String offerJson = mockMvc.perform(post("/api/offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Java collections practice",
                                 "description": "Beginner exercises on lists and maps",
                                 "topicTags": ["collections"], "tutorId": %d}
                                """.formatted(tutorId.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tutorId").value(tutorId.longValue()))
                .andReturn().getResponse().getContentAsString();
        Number offerId = JsonPath.read(offerJson, "$.id");

        // Find each record by tag
        mockMvc.perform(get("/api/tutors").param("tag", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Asha Rao"));

        mockMvc.perform(get("/api/offers").param("tag", "collections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Java collections practice"));

        // Retrieve the listing through its owner
        mockMvc.perform(get("/api/tutors/{id}/offers", tutorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(offerId.intValue())));
    }

    @Test
    void duplicateContactEmailIsRejected() throws Exception {
        String body = """
                {"name": "Asha Rao", "contactEmail": "asha@example.test", "subjectTags": ["java"]}
                """;
        mockMvc.perform(post("/api/tutors").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/tutors").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void offerMustReferToExistingProfile() throws Exception {
        mockMvc.perform(post("/api/offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Orphan listing", "tutorId": 999999}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputIsRejected() throws Exception {
        mockMvc.perform(post("/api/tutors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "contactEmail": "not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.contactEmail").exists());
    }
}
