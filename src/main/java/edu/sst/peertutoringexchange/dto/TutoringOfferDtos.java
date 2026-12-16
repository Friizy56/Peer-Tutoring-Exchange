package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.LearnerLevel;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Request and response bodies for the TutoringOffer module. */
public final class TutoringOfferDtos {

    private TutoringOfferDtos() {
    }

    public record CreateTutoringOfferRequest(
            @NotBlank @Size(max = 150) String title,
            @Size(max = 2000) String description,
            LearnerLevel learnerLevel,
            Set<@NotBlank @Size(max = 50) String> topicTags,
            @NotNull Long tutorId) {
    }

    public record TutoringOfferResponse(
            Long id,
            String title,
            String description,
            LearnerLevel learnerLevel,
            Set<String> topicTags,
            Long tutorId) {

        public static TutoringOfferResponse from(TutoringOffer offer) {
            return new TutoringOfferResponse(
                    offer.getId(),
                    offer.getTitle(),
                    offer.getDescription(),
                    offer.getLearnerLevel(),
                    Set.copyOf(offer.getTopicTags()),
                    offer.getTutor().getId());
        }
    }
}
