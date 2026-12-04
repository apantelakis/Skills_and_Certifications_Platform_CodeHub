package com.codehub.platform.certification.model;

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
import java.time.LocalDate;
import java.util.Objects;

/** A learner's certification record (UC-08, Glossary 2.8.2). */
@Entity
@Table(name = "certifications")
public class Certification {

    /** Glossary 2.8.3: "Expiring" means it expires within 90 days. */
    public static final int EXPIRING_WINDOW_DAYS = 90;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learner_profile_id", nullable = false)
    private LearnerProfile learnerProfile;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "issuing_organisation", nullable = false, length = 200)
    private String issuingOrganisation;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "credential_id", length = 100)
    private String credentialId;

    @Column(name = "verification_url", length = 2048)
    private String verificationUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_file_id")
    private StoredFile certificateFile;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 20)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Certification() {
        // for JPA
    }

    public Certification(LearnerProfile learnerProfile, String title, String issuingOrganisation,
                         LocalDate issueDate, LocalDate expiryDate) {
        this.learnerProfile = Objects.requireNonNull(learnerProfile, "learnerProfile");
        this.title = Objects.requireNonNull(title, "title");
        this.issuingOrganisation = Objects.requireNonNull(issuingOrganisation, "issuingOrganisation");
        setDates(issueDate, expiryDate);
    }

    /** UC-08 A1: the expiry date must be after the issue date. */
    public void setDates(LocalDate issueDate, LocalDate expiryDate) {
        Objects.requireNonNull(issueDate, "issueDate");
        if (expiryDate != null && !expiryDate.isAfter(issueDate)) {
            throw new IllegalArgumentException("Expiry date must be after the issue date");
        }
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
    }

    /** Glossary 2.8.3 - computed from the expiry date relative to {@code today}. */
    public CertificationValidity validityOn(LocalDate today) {
        if (expiryDate == null) {
            return CertificationValidity.NO_EXPIRY;
        }
        if (expiryDate.isBefore(today)) {
            return CertificationValidity.EXPIRED;
        }
        if (!expiryDate.isAfter(today.plusDays(EXPIRING_WINDOW_DAYS))) {
            return CertificationValidity.EXPIRING;
        }
        return CertificationValidity.VALID;
    }

    /** UC-08 A3: editing a Reviewed or Changes Required record sends it back to Pending. */
    public void resubmitForReview() {
        this.reviewStatus = ReviewStatus.PENDING;
    }

    /** Applies a reviewer's decision. Called by {@link com.codehub.platform.review.model.Review}. */
    public void applyReview(ReviewStatus decision) {
        if (decision == ReviewStatus.PENDING) {
            throw new IllegalArgumentException("A review decision cannot be PENDING");
        }
        this.reviewStatus = decision;
    }

    public Long getId() { return id; }
    public LearnerProfile getLearnerProfile() { return learnerProfile; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = Objects.requireNonNull(title, "title"); }
    public String getIssuingOrganisation() { return issuingOrganisation; }
    public void setIssuingOrganisation(String issuingOrganisation) { this.issuingOrganisation = Objects.requireNonNull(issuingOrganisation, "issuingOrganisation"); }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getCredentialId() { return credentialId; }
    public void setCredentialId(String credentialId) { this.credentialId = credentialId; }
    public String getVerificationUrl() { return verificationUrl; }
    public void setVerificationUrl(String verificationUrl) { this.verificationUrl = verificationUrl; }
    public StoredFile getCertificateFile() { return certificateFile; }
    public void setCertificateFile(StoredFile certificateFile) { this.certificateFile = certificateFile; }
    public ReviewStatus getReviewStatus() { return reviewStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
