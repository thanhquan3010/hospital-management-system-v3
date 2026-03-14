package com.hospital.repository;

import com.hospital.entity.InsClaim;
import com.hospital.enums.InsClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsClaimRepository extends JpaRepository<InsClaim, Long> {
    List<InsClaim> findAllByOrderByCreatedAtDesc();

    long countByStatus(InsClaimStatus status);
}
