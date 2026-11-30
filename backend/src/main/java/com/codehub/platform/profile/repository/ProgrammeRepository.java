package com.codehub.platform.profile.repository;

import com.codehub.platform.profile.model.Programme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgrammeRepository extends JpaRepository<Programme, Long> {

    List<Programme> findByActiveTrueOrderByName();
}
