package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileDtos.CreateTutorProfileRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileDtos.TutorProfileResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferDtos.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/tutors")
public class TutorProfileController {

    private final TutorProfileService tutorProfileService;
    private final TutoringOfferService tutoringOfferService;

    public TutorProfileController(TutorProfileService tutorProfileService,
                                  TutoringOfferService tutoringOfferService) {
        this.tutorProfileService = tutorProfileService;
        this.tutoringOfferService = tutoringOfferService;
    }

    @PostMapping
    public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody CreateTutorProfileRequest request) {
        TutorProfileResponse created = tutorProfileService.create(request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @GetMapping("/{id}")
    public TutorProfileResponse get(@PathVariable Long id) {
        return tutorProfileService.get(id);
    }

    /** Lists tutors, optionally filtered by subject tag: {@code GET /api/tutors?tag=java}. */
    @GetMapping
    public List<TutorProfileResponse> list(@RequestParam(required = false) String tag) {
        return tutorProfileService.list(tag);
    }

    /** Listings owned by one tutor: {@code GET /api/tutors/{id}/offers}. */
    @GetMapping("/{id}/offers")
    public List<TutoringOfferResponse> offers(@PathVariable Long id) {
        return tutoringOfferService.listByTutor(id);
    }
}
