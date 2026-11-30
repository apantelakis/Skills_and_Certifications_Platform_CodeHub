package com.codehub.platform.account.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    private static final Instant NOW = Instant.parse("2026-11-25T10:00:00Z");

    @Test
    void emailIsNormalised() {
        assertThat(new User("  Nikos@CodeHub.GR ", "Nikos", Role.LEARNER).getEmail()).isEqualTo("nikos@codehub.gr");
    }

    @Test
    void fifthFailedLoginLocksAccountFor15Minutes() {
        User user = new User("a@codehub.gr", "A", Role.LEARNER);
        for (int i = 0; i < 4; i++) {
            user.recordFailedLogin(NOW);
        }
        assertThat(user.isLocked(NOW)).isFalse();

        user.recordFailedLogin(NOW);

        assertThat(user.isLocked(NOW)).isTrue();
        assertThat(user.isLocked(NOW.plusSeconds(15 * 60 - 1))).isTrue();
        assertThat(user.isLocked(NOW.plusSeconds(15 * 60))).isFalse();
    }

    @Test
    void successfulLoginResetsCounter() {
        User user = new User("a@codehub.gr", "A", Role.LEARNER);
        user.recordFailedLogin(NOW);
        user.recordSuccessfulLogin();
        assertThat(user.getFailedLoginAttempts()).isZero();
    }
}
