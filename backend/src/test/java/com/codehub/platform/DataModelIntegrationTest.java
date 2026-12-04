package com.codehub.platform;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import com.codehub.platform.account.repository.UserRepository;
import com.codehub.platform.certification.model.Certification;
import com.codehub.platform.certification.model.StoredFile;
import com.codehub.platform.profile.model.Enrolment;
import com.codehub.platform.profile.model.LearnerProfile;
import com.codehub.platform.profile.model.Programme;
import com.codehub.platform.review.model.Review;
import com.codehub.platform.review.model.ReviewStatus;
import com.codehub.platform.review.model.TrainerAssignment;
import com.codehub.platform.review.repository.ReviewRepository;
import com.codehub.platform.review.repository.TrainerAssignmentRepository;
import com.codehub.platform.skills.model.LearnerSkill;
import com.codehub.platform.skills.model.ProficiencyLevel;
import com.codehub.platform.skills.model.Skill;
import com.codehub.platform.skills.model.SkillCategory;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Persists a full object graph against real PostgreSQL and checks that the database itself
 * enforces the documented rules, even if a future code path skips the Java validation.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class DataModelIntegrationTest {

    @Autowired TestEntityManager em;
    @Autowired UserRepository users;
    @Autowired TrainerAssignmentRepository assignments;
    @Autowired ReviewRepository reviews;

    private User trainer;
    private LearnerProfile learner;
    private LearnerProfile otherLearner;

    @BeforeEach
    void setUp() {
        trainer = em.persist(activeUser("trainer@codehub.gr", "Maria Trainer", Role.TRAINER));
        learner = em.persist(new LearnerProfile(em.persist(activeUser("learner@codehub.gr", "Nikos Learner", Role.LEARNER))));
        otherLearner = em.persist(new LearnerProfile(em.persist(activeUser("other@codehub.gr", "Eleni Other", Role.LEARNER))));
        em.persist(new TrainerAssignment(trainer, learner));
    }

    @Test
    void persistsFullGraphAndRecordsReviewAuditTrail() {
        Programme programme = em.persist(new Programme("Java Bootcamp", null));
        em.persist(new Enrolment(learner, programme));

        SkillCategory languages = em.persist(new SkillCategory("Programming Languages", null));
        Skill java = em.persist(new Skill(languages, "Java", null));
        LearnerSkill learnerJava = em.persist(new LearnerSkill(learner, java, ProficiencyLevel.ADVANCED));

        StoredFile file = em.persist(new StoredFile("certs/3f9a.pdf", "aws.pdf", "application/pdf", 120_000, learner.getUser()));
        Certification cert = new Certification(learner, "AWS Certified Cloud Practitioner", "Amazon Web Services",
                LocalDate.of(2026, 3, 1), LocalDate.of(2029, 3, 1));
        cert.setCertificateFile(file);
        em.persist(cert);

        em.persist(Review.ofSkill(learnerJava, trainer, ReviewStatus.REVIEWED, "Solid project work", ProficiencyLevel.INTERMEDIATE));
        em.persist(Review.ofCertification(cert, trainer, ReviewStatus.CHANGES_REQUIRED, "Please upload the full certificate"));
        em.flush();
        em.clear();

        LearnerSkill reloaded = em.find(LearnerSkill.class, learnerJava.getId());
        assertThat(reloaded.getSelfDeclaredLevel()).isEqualTo(ProficiencyLevel.ADVANCED);   // kept separate...
        assertThat(reloaded.getAssessedLevel()).isEqualTo(ProficiencyLevel.INTERMEDIATE);   // ...from the assessment
        assertThat(reloaded.getReviewStatus()).isEqualTo(ReviewStatus.REVIEWED);
        assertThat(em.find(Certification.class, cert.getId()).getReviewStatus()).isEqualTo(ReviewStatus.CHANGES_REQUIRED);
        assertThat(reviews.findByCertificationIdOrderByCreatedAtDesc(cert.getId())).hasSize(1);
    }

    @Test
    void trainerAssignmentCheckDistinguishesLearners() {
        assertThat(assignments.existsByTrainerIdAndLearnerProfileId(trainer.getId(), learner.getId())).isTrue();
        assertThat(assignments.existsByTrainerIdAndLearnerProfileId(trainer.getId(), otherLearner.getId())).isFalse();
    }

    @Test
    void emailsAreUniqueIgnoringCase() {
        assertThat(users.findByEmail(User.normaliseEmail("  Trainer@CodeHub.gr "))).isPresent();
        assertThatThrownBy(() -> nativeInsertUser("TRAINER@codehub.gr")).isInstanceOf(PersistenceException.class);
    }

    @Test
    void databaseRejectsExpiryBeforeIssueDate() {
        assertThatThrownBy(() -> em.getEntityManager().createNativeQuery("""
                INSERT INTO certifications (learner_profile_id, title, issuing_organisation, issue_date, expiry_date)
                VALUES (?1, 'X', 'Y', DATE '2026-05-01', DATE '2026-04-01')""")
                .setParameter(1, learner.getId())
                .executeUpdate())
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void databaseRejectsChangesRequiredWithoutFeedback() {
        Certification cert = em.persist(new Certification(learner, "OCP", "Oracle", LocalDate.of(2025, 1, 1), null));
        em.flush();
        assertThatThrownBy(() -> em.getEntityManager().createNativeQuery("""
                INSERT INTO reviews (certification_id, reviewer_id, status, feedback)
                VALUES (?1, ?2, 'CHANGES_REQUIRED', '   ')""")
                .setParameter(1, cert.getId())
                .setParameter(2, trainer.getId())
                .executeUpdate())
                .isInstanceOf(PersistenceException.class);
    }

    private void nativeInsertUser(String email) {
        em.getEntityManager().createNativeQuery(
                        "INSERT INTO users (email, full_name, role) VALUES (?1, 'Duplicate', 'TRAINER')")
                .setParameter(1, email)
                .executeUpdate();
    }

    private static User activeUser(String email, String name, Role role) {
        User user = new User(email, name, role);
        user.activate("$2a$10$placeholderhashplaceholderhashplaceholderhashplacehold");
        return user;
    }
}
