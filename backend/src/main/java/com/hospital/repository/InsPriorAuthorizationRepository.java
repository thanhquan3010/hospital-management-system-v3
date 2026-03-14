package com.hospital.repository;

import com.hospital.entity.InsPriorAuthorization;
import com.hospital.enums.InsPriorAuthorizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsPriorAuthorizationRepository extends JpaRepository<InsPriorAuthorization, Long> {
    List<InsPriorAuthorization> findAllByOrderByCreatedAtDesc();

    long countByStatus(InsPriorAuthorizationStatus status);
}
