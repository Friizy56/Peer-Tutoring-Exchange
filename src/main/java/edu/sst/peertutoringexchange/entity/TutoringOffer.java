package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A tutoring listing: what a tutor will teach and the intended learner level.
 * Every offer must belong to an existing {@link TutorProfile} (enforced by a non-null foreign key).
 */
@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "learner_level", length = 20)
    private LearnerLevel learnerLevel;

    @ElementCollection
    @CollectionTable(name = "offer_topic_tags", joinColumns = @JoinColumn(name = "offer_id"))
    @Column(name = "tag", nullable = false, length = 50)
    private Set<String> topicTags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tutor_id", nullable = false, foreignKey = @ForeignKey(name = "fk_offer_tutor"))
    private TutorProfile tutor;

    protected TutoringOffer() {
        // for JPA
    }

    public TutoringOffer(String title, String description, LearnerLevel learnerLevel,
                         Set<String> topicTags, TutorProfile tutor) {
        this.title = title;
        this.description = description;
        this.learnerLevel = learnerLevel;
        setTopicTags(topicTags);
        this.tutor = tutor;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LearnerLevel getLearnerLevel() {
        return learnerLevel;
    }

    public void setLearnerLevel(LearnerLevel learnerLevel) {
        this.learnerLevel = learnerLevel;
    }

    public Set<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(Set<String> topicTags) {
        this.topicTags.clear();
        if (topicTags != null) {
            this.topicTags.addAll(topicTags);
        }
    }

    public TutorProfile getTutor() {
        return tutor;
    }

    public void setTutor(TutorProfile tutor) {
        this.tutor = tutor;
    }
}
