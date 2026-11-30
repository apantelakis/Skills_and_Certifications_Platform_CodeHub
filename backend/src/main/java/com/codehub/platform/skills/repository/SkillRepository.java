package com.codehub.platform.skills.repository;

import com.codehub.platform.skills.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByCategoryIdOrderByName(Long categoryId);

    List<Skill> findByActiveTrueAndNameContainingIgnoreCaseOrderByName(String query);
}
