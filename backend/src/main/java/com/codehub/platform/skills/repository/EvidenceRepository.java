package com.codehub.platform.skills.repository;

import com.codehub.platform.skills.model.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvidenceRepository extends JpaRepository<Evidence, Long> {

    List<Evidence> findByLearnerSkillId(Long learnerSkillId);
}
