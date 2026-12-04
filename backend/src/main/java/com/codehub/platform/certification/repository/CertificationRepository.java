package com.codehub.platform.certification.repository;

import com.codehub.platform.certification.model.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CertificationRepository extends JpaRepository<Certification, Long> {

    List<Certification> findByLearnerProfileIdOrderByIssueDateDesc(Long learnerProfileId);
}
