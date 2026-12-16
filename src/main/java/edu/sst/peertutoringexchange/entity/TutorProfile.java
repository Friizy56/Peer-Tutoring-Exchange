package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A tutor in the directory. One profile can own many {@link TutoringOffer} listings.
 */
@Entity
@Table(name = "tutor_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_tutor_contact_email", columnNames = "contact_email"))
public class TutorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;

    @Column(length = 2000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "tutor_subject_tags", joinColumns = @JoinColumn(name = "tutor_id"))
    @Column(name = "tag", nullable = false, length = 50)
    private Set<String> subjectTags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "tutor")
    private List<TutoringOffer> offers = new ArrayList<>();

    protected TutorProfile() {
        // for JPA
    }

    public TutorProfile(String name, String contactEmail, String bio, Set<String> subjectTags) {
        this.name = name;
        this.contactEmail = contactEmail;
        this.bio = bio;
        setSubjectTags(subjectTags);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(Set<String> subjectTags) {
        this.subjectTags.clear();
        if (subjectTags != null) {
            this.subjectTags.addAll(subjectTags);
        }
    }

    public List<TutoringOffer> getOffers() {
        return offers;
    }
}
