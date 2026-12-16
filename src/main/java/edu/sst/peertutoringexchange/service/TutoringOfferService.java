package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferDtos.CreateTutoringOfferRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferDtos.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.NotFoundException;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileService tutorProfileService;

    public TutoringOfferService(TutoringOfferRepository tutoringOfferRepository,
                                TutorProfileService tutorProfileService) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileService = tutorProfileService;
    }

    /** Creates a listing; the referenced tutor profile must already exist. */
    @Transactional
    public TutoringOfferResponse create(CreateTutoringOfferRequest request) {
        TutorProfile tutor = tutorProfileService.findEntity(request.tutorId());
        TutoringOffer offer = new TutoringOffer(
                request.title().trim(),
                request.description(),
                request.learnerLevel(),
                Tags.normalize(request.topicTags()),
                tutor);
        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    public TutoringOfferResponse get(Long id) {
        return tutoringOfferRepository.findById(id)
                .map(TutoringOfferResponse::from)
                .orElseThrow(() -> new NotFoundException("Tutoring offer " + id + " not found"));
    }

    public List<TutoringOfferResponse> list(String tag) {
        List<TutoringOffer> offers = (tag == null || tag.isBlank())
                ? tutoringOfferRepository.findAll()
                : tutoringOfferRepository.findByTopicTag(Tags.normalize(tag));
        return offers.stream().map(TutoringOfferResponse::from).toList();
    }

    /** All listings owned by one tutor. */
    public List<TutoringOfferResponse> listByTutor(Long tutorId) {
        tutorProfileService.findEntity(tutorId);
        return tutoringOfferRepository.findByTutorIdOrderByIdAsc(tutorId).stream()
                .map(TutoringOfferResponse::from)
                .toList();
    }
}
