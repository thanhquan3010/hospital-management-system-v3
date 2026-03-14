package com.hospital.repository;

import com.hospital.entity.InsPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsPolicyRepository extends JpaRepository<InsPolicy, Long> {
    List<InsPolicy> findAllByOrderByCreatedAtDesc();
}
