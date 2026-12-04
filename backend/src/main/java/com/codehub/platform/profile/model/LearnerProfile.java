package com.codehub.platform.profile.model;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * The learner's profile (UC-04). The name lives on {@link User}; programmes come from {@link Enrolment};
 * skills and certifications reference this profile.
 */
@Entity
@Table(name = "learner_profiles")
public class LearnerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "professional_background", columnDefinition = "text")
    private String professionalBackground;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LearnerProfile() {
        // for JPA
    }

    public LearnerProfile(User user) {
        Objects.requireNonNull(user, "user");
        if (user.getRole() != Role.LEARNER) {
            throw new IllegalArgumentException("Only learners have a learner profile");
        }
        this.user = user;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getProfessionalBackground() { return professionalBackground; }
    public void setProfessionalBackground(String professionalBackground) { this.professionalBackground = professionalBackground; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
