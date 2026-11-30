package com.codehub.platform.skills.model;

import com.codehub.platform.profile.model.LearnerProfile;
import com.codehub.platform.review.model.ReviewStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * A catalogue skill on a learner's profile (UC-06).
 * Self-declared and trainer-assessed proficiency are stored separately and must never be merged.
 */
@Entity
@Table(name = "learner_skills")
public class LearnerSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learner_profile_id", nullable = false)
    private LearnerProfile learnerProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "self_declared_level", nullable = false, length = 20)
    private ProficiencyLevel selfDeclaredLevel;

    /** Set only by a trainer or administrator through a review (UC-09). */
    @Enumerated(EnumType.STRING)
    @Column(name = "assessed_level", length = 20)
    private ProficiencyLevel assessedLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 20)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LearnerSkill() {
        // for JPA
    }

    public LearnerSkill(LearnerProfile learnerProfile, Skill skill, ProficiencyLevel selfDeclaredLevel) {
        this.learnerProfile = Objects.requireNonNull(learnerProfile, "learnerProfile");
        this.skill = Objects.requireNonNull(skill, "skill");
        this.selfDeclaredLevel = Objects.requireNonNull(selfDeclaredLevel, "selfDeclaredLevel");
    }

    /** A learner edit sends the record back to the review queue. */
    public void changeSelfDeclaredLevel(ProficiencyLevel level) {
        this.selfDeclaredLevel = Objects.requireNonNull(level, "level");
        this.reviewStatus = ReviewStatus.PENDING;
    }

    /** Applies a reviewer's decision. Called by {@link com.codehub.platform.review.model.Review}. */
    public void applyReview(ReviewStatus decision, ProficiencyLevel assessedLevel) {
        if (decision == ReviewStatus.PENDING) {
            throw new IllegalArgumentException("A review decision cannot be PENDING");
        }
        this.reviewStatus = decision;
        if (assessedLevel != null) {
            this.assessedLevel = assessedLevel;
        }
    }

    public Long getId() { return id; }
    public LearnerProfile getLearnerProfile() { return learnerProfile; }
    public Skill getSkill() { return skill; }
    public ProficiencyLevel getSelfDeclaredLevel() { return selfDeclaredLevel; }
    public ProficiencyLevel getAssessedLevel() { return assessedLevel; }
    public ReviewStatus getReviewStatus() { return reviewStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
