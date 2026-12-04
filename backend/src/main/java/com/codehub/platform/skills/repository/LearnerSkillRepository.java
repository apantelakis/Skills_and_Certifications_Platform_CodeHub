package com.codehub.platform.skills.repository;

import com.codehub.platform.skills.model.LearnerSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearnerSkillRepository extends JpaRepository<LearnerSkill, Long> {

    List<LearnerSkill> findByLearnerProfileId(Long learnerProfileId);

    Optional<LearnerSkill> findByLearnerProfileIdAndSkillId(Long learnerProfileId, Long skillId);

    /** UC-05 2b: a skill in use can be deactivated but not deleted. */
    boolean existsBySkillId(Long skillId);
}
