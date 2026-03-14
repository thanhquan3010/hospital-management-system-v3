package com.hospital.repository;

import com.hospital.entity.SymptomCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SymptomCheckRepository extends JpaRepository<SymptomCheck, Long> {
    List<SymptomCheck> findByUserIdOrderByCreatedAtDesc(Long userId);
}
