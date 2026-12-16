package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileDtos.CreateTutorProfileRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileDtos.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.ConflictException;
import edu.sst.peertutoringexchange.exception.NotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(CreateTutorProfileRequest request) {
        String email = request.contactEmail().trim().toLowerCase(Locale.ROOT);
        if (tutorProfileRepository.existsByContactEmailIgnoreCase(email)) {
            throw new ConflictException("A tutor profile with contact email " + email + " already exists");
        }
        TutorProfile tutor = new TutorProfile(
                request.name().trim(), email, request.bio(), Tags.normalize(request.subjectTags()));
        return TutorProfileResponse.from(tutorProfileRepository.save(tutor));
    }

    public TutorProfileResponse get(Long id) {
        return TutorProfileResponse.from(findEntity(id));
    }

    public List<TutorProfileResponse> list(String tag) {
        List<TutorProfile> tutors = (tag == null || tag.isBlank())
                ? tutorProfileRepository.findAll()
                : tutorProfileRepository.findBySubjectTag(Tags.normalize(tag));
        return tutors.stream().map(TutorProfileResponse::from).toList();
    }

    TutorProfile findEntity(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tutor profile " + id + " not found"));
    }
}
