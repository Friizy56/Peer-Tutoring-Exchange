package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Request and response bodies for the TutorProfile module. */
public final class TutorProfileDtos {

    private TutorProfileDtos() {
    }

    public record CreateTutorProfileRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank @Email @Size(max = 254) String contactEmail,
            @Size(max = 2000) String bio,
            Set<@NotBlank @Size(max = 50) String> subjectTags) {
    }

    public record TutorProfileResponse(
            Long id,
            String name,
            String contactEmail,
            String bio,
            Set<String> subjectTags) {

        public static TutorProfileResponse from(TutorProfile tutor) {
            return new TutorProfileResponse(
                    tutor.getId(),
                    tutor.getName(),
                    tutor.getContactEmail(),
                    tutor.getBio(),
                    Set.copyOf(tutor.getSubjectTags()));
        }
    }
}
