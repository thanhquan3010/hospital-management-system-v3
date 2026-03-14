package com.hospital.repository;

import com.hospital.entity.InsEligibilityCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsEligibilityCheckRepository extends JpaRepository<InsEligibilityCheck, Long> {
    List<InsEligibilityCheck> findAllByOrderByCreatedAtDesc();
}
