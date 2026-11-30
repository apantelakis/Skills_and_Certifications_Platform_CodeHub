package com.codehub.platform.review.repository;

import com.codehub.platform.review.model.TrainerAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerAssignmentRepository extends JpaRepository<TrainerAssignment, Long> {

    /** The object-level access check: may this trainer see this learner's data? (NFR-02) */
    boolean existsByTrainerIdAndLearnerProfileId(Long trainerId, Long learnerProfileId);

    List<TrainerAssignment> findByTrainerId(Long trainerId);
}
