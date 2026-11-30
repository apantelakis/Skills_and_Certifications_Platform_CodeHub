package com.codehub.platform.account.repository;

import com.codehub.platform.account.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Pass an email normalised with {@link User#normaliseEmail(String)}. */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
