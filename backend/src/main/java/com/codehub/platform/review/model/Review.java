package com.codehub.platform.review.model;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import com.codehub.platform.certification.model.Certification;
import com.codehub.platform.skills.model.LearnerSkill;
import com.codehub.platform.skills.model.ProficiencyLevel;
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

import java.time.Instant;
import java.util.Objects;

/**
 * One review decision on a skill or a certification (UC-09). Reviews are append-only:
 * together they form the audit trail of who changed a status, when, and why (NFR-10).
 * <p>
 * Use the factory methods; they validate the decision and apply it to the reviewed record.
 * Whether the reviewer may review this learner (trainer assignment) is checked in ReviewService.
 */
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learner_skill_id")
    private LearnerSkill learnerSkill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certification_id")
    private Certification certification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewStatus status;

    @Column(columnDefinition = "text")
    private String feedback;

    @Enumerated(EnumType.STRING)
    @Column(name = "assessed_level", length = 20)
    private ProficiencyLevel assessedLevel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Review() {
        // for JPA
    }

    private Review(User reviewer, ReviewStatus status, String feedback) {
        Objects.requireNonNull(reviewer, "reviewer");
        Objects.requireNonNull(status, "status");
        if (reviewer.getRole() != Role.TRAINER && reviewer.getRole() != Role.ADMINISTRATOR) {
            throw new IllegalArgumentException("Only trainers and administrators can review records");
        }
        if (status == ReviewStatus.PENDING) {
            throw new IllegalArgumentException("A review decision must be REVIEWED or CHANGES_REQUIRED");
        }
        if (status == ReviewStatus.CHANGES_REQUIRED && (feedback == null || feedback.isBlank())) {
            throw new IllegalArgumentException("Feedback is required when changes are required");  // UC-09 3a
        }
        this.reviewer = reviewer;
        this.status = status;
        this.feedback = feedback;
    }

    /** Reviews a learner skill; {@code assessedLevel} is the trainer-assessed proficiency (optional). */
    public static Review ofSkill(LearnerSkill skill, User reviewer, ReviewStatus status,
                                 String feedback, ProficiencyLevel assessedLevel) {
        Review review = new Review(reviewer, status, feedback);
        review.learnerSkill = Objects.requireNonNull(skill, "skill");
        review.assessedLevel = assessedLevel;
        skill.applyReview(status, assessedLevel);
        return review;
    }

    public static Review ofCertification(Certification certification, User reviewer, ReviewStatus status,
                                         String feedback) {
        Review review = new Review(reviewer, status, feedback);
        review.certification = Objects.requireNonNull(certification, "certification");
        certification.applyReview(status);
        return review;
    }

    public Long getId() { return id; }
    public LearnerSkill getLearnerSkill() { return learnerSkill; }
    public Certification getCertification() { return certification; }
    public User getReviewer() { return reviewer; }
    public ReviewStatus getStatus() { return status; }
    public String getFeedback() { return feedback; }
    public ProficiencyLevel getAssessedLevel() { return assessedLevel; }
    public Instant getCreatedAt() { return createdAt; }
}
