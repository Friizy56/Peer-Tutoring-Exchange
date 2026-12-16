package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    List<TutoringOffer> findByTutorIdOrderByIdAsc(Long tutorId);

    @Query("select distinct o from TutoringOffer o join o.topicTags tag where tag = :tag order by o.id")
    List<TutoringOffer> findByTopicTag(@Param("tag") String tag);
}
