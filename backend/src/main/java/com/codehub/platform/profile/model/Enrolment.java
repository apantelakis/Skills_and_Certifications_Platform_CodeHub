package com.codehub.platform.profile.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/** Links a learner to a programme. Managed by administrators only (UC-03, UC-04). */
@Entity
@Table(name = "enrolments")
public class Enrolment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learner_profile_id", nullable = false)
    private LearnerProfile learnerProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "programme_id", nullable = false)
    private Programme programme;

    @CreationTimestamp
    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private Instant enrolledAt;

    protected Enrolment() {
        // for JPA
    }

    public Enrolment(LearnerProfile learnerProfile, Programme programme) {
        this.learnerProfile = Objects.requireNonNull(learnerProfile, "learnerProfile");
        this.programme = Objects.requireNonNull(programme, "programme");
    }

    public Long getId() { return id; }
    public LearnerProfile getLearnerProfile() { return learnerProfile; }
    public Programme getProgramme() { return programme; }
    public Instant getEnrolledAt() { return enrolledAt; }
}
