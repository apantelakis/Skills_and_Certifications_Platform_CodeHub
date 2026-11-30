package com.codehub.platform.skills.model;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;

import com.codehub.platform.certification.model.StoredFile;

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

/** Proof attached to a learner skill: a completed training, a project or a document (UC-07). */
@Entity
@Table(name = "evidence")
public class Evidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "learner_skill_id", nullable = false)
    private LearnerSkill learnerSkill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EvidenceType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "link_url", length = 2048)
    private String linkUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stored_file_id")
    private StoredFile storedFile;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Evidence() {
        // for JPA
    }

    public Evidence(LearnerSkill learnerSkill, EvidenceType type, String title, String description,
                    String linkUrl, StoredFile storedFile) {
        this.learnerSkill = Objects.requireNonNull(learnerSkill, "learnerSkill");
        this.type = Objects.requireNonNull(type, "type");
        this.title = Objects.requireNonNull(title, "title");
        this.description = description;
        this.linkUrl = linkUrl;
        this.storedFile = storedFile;
    }

    public Long getId() { return id; }
    public LearnerSkill getLearnerSkill() { return learnerSkill; }
    public EvidenceType getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLinkUrl() { return linkUrl; }
    public StoredFile getStoredFile() { return storedFile; }
    public Instant getCreatedAt() { return createdAt; }
}