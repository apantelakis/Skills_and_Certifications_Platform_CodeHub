package com.codehub.platform.skills.repository;

import com.codehub.platform.skills.model.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillCategoryRepository extends JpaRepository<SkillCategory, Long> {

    List<SkillCategory> findByActiveTrueOrderByName();
}
