package com.codehub.platform.review.model;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import com.codehub.platform.profile.model.LearnerProfile;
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

/**
 * An administrator's link between a trainer and a learner (Glossary 2.6.2 "Assigned Learner").
 * Every trainer access to learner data, including file downloads, must check that such a link exists (NFR-02).
 */
@Entity
@Table(name = "trainer_assignments")
public class TrainerAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainer_id", nullable = false)
    private User trainer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learner_profile_id", nullable = false)
    private LearnerProfile learnerProfile;

    @CreationTimestamp
    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    protected TrainerAssignment() {
        // for JPA
    }

    public TrainerAssignment(User trainer, LearnerProfile learnerProfile) {
        Objects.requireNonNull(trainer, "trainer");
        if (trainer.getRole() != Role.TRAINER) {
            throw new IllegalArgumentException("Only trainers can be assigned to learners");
        }
        this.trainer = trainer;
        this.learnerProfile = Objects.requireNonNull(learnerProfile, "learnerProfile");
    }

    public Long getId() { return id; }
    public User getTrainer() { return trainer; }
    public LearnerProfile getLearnerProfile() { return learnerProfile; }
    public Instant getAssignedAt() { return assignedAt; }
}
