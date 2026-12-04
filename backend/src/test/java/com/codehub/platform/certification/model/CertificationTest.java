package com.codehub.platform.certification.model;

import com.codehub.platform.account.model.Role;
import com.codehub.platform.account.model.User;
import com.codehub.platform.profile.model.LearnerProfile;
import com.codehub.platform.review.model.ReviewStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CertificationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 25);
    private final LearnerProfile learner = new LearnerProfile(new User("l@codehub.gr", "L", Role.LEARNER));

    private Certification expiringOn(LocalDate expiry) {
        return new Certification(learner, "Cert", "Org", LocalDate.of(2020, 1, 1), expiry);
    }

    @Test
    void validityFollowsGlossaryDefinition() {
        assertThat(expiringOn(null).validityOn(TODAY)).isEqualTo(CertificationValidity.NO_EXPIRY);
        assertThat(expiringOn(TODAY.minusDays(1)).validityOn(TODAY)).isEqualTo(CertificationValidity.EXPIRED);
        assertThat(expiringOn(TODAY).validityOn(TODAY)).isEqualTo(CertificationValidity.EXPIRING);
        assertThat(expiringOn(TODAY.plusDays(90)).validityOn(TODAY)).isEqualTo(CertificationValidity.EXPIRING);
        assertThat(expiringOn(TODAY.plusDays(91)).validityOn(TODAY)).isEqualTo(CertificationValidity.VALID);
    }

    @Test
    void expiryMustBeAfterIssueDate() {
        LocalDate issued = LocalDate.of(2026, 5, 1);
        assertThatThrownBy(() -> new Certification(learner, "Cert", "Org", issued, issued))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("after the issue date");
    }

    @Test
    void editingAReviewedRecordSendsItBackToPending() {
        Certification cert = expiringOn(null);
        cert.applyReview(ReviewStatus.REVIEWED);
        cert.resubmitForReview();
        assertThat(cert.getReviewStatus()).isEqualTo(ReviewStatus.PENDING);
    }
}
