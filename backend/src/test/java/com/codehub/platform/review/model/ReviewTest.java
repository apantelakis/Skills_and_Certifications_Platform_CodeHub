package com.codehub.platform.review.model;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import com.codehub.platform.certification.model.Certification;
import com.codehub.platform.profile.model.LearnerProfile;
import com.codehub.platform.skills.model.LearnerSkill;
import com.codehub.platform.skills.model.ProficiencyLevel;
import com.codehub.platform.skills.model.Skill;
import com.codehub.platform.skills.model.SkillCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewTest {

    private final User trainer = new User("t@codehub.gr", "T", Role.TRAINER);
    private final User learnerUser = new User("l@codehub.gr", "L", Role.LEARNER);
    private final LearnerProfile learner = new LearnerProfile(learnerUser);
    private final Certification cert = new Certification(learner, "Cert", "Org", LocalDate.of(2025, 1, 1), null);

    @Test
    void changesRequiredNeedsFeedback() {
        assertThatThrownBy(() -> Review.ofCertification(cert, trainer, ReviewStatus.CHANGES_REQUIRED, "  "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(cert.getReviewStatus()).isEqualTo(ReviewStatus.PENDING);  // record untouched
    }

    @Test
    void learnersCannotReview() {
        assertThatThrownBy(() -> Review.ofCertification(cert, learnerUser, ReviewStatus.REVIEWED, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pendingIsNotADecision() {
        assertThatThrownBy(() -> Review.ofCertification(cert, trainer, ReviewStatus.PENDING, "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void skillReviewSetsAssessedLevelWithoutTouchingSelfDeclared() {
        Skill sql = new Skill(new SkillCategory("Databases", null), "SQL", null);
        LearnerSkill skill = new LearnerSkill(learner, sql, ProficiencyLevel.EXPERT);

        Review.ofSkill(skill, trainer, ReviewStatus.REVIEWED, null, ProficiencyLevel.ADVANCED);

        assertThat(skill.getSelfDeclaredLevel()).isEqualTo(ProficiencyLevel.EXPERT);
        assertThat(skill.getAssessedLevel()).isEqualTo(ProficiencyLevel.ADVANCED);
        assertThat(skill.getReviewStatus()).isEqualTo(ReviewStatus.REVIEWED);
    }
}
