package com.hospital.repository;

import com.hospital.entity.InsClaimDenial;
import com.hospital.enums.InsClaimDenialStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsClaimDenialRepository extends JpaRepository<InsClaimDenial, Long> {
    List<InsClaimDenial> findAllByOrderByCreatedAtDesc();

    long countByStatus(InsClaimDenialStatus status);
}
