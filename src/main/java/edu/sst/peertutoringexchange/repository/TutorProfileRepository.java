package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    boolean existsByContactEmailIgnoreCase(String contactEmail);

    @Query("select distinct t from TutorProfile t join t.subjectTags tag where tag = :tag order by t.id")
    List<TutorProfile> findBySubjectTag(@Param("tag") String tag);
}
