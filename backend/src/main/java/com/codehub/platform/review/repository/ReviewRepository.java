package com.codehub.platform.review.repository;

import com.codehub.platform.review.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByLearnerSkillIdOrderByCreatedAtDesc(Long learnerSkillId);

    List<Review> findByCertificationIdOrderByCreatedAtDesc(Long certificationId);
}
