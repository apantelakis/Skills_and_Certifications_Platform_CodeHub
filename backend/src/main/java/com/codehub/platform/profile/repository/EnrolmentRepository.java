package com.codehub.platform.profile.repository;

import com.codehub.platform.profile.model.Enrolment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrolmentRepository extends JpaRepository<Enrolment, Long> {

    List<Enrolment> findByLearnerProfileId(Long learnerProfileId);

    boolean existsByLearnerProfileIdAndProgrammeId(Long learnerProfileId, Long programmeId);
}
