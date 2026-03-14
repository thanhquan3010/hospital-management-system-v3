package com.hospital.repository;

import com.hospital.entity.HrShiftAssignment;
import com.hospital.enums.HrShiftAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HrShiftAssignmentRepository extends JpaRepository<HrShiftAssignment, Long> {
    List<HrShiftAssignment> findAllByOrderByShiftDateAscCreatedAtDesc();

    long countByShiftDateBetween(LocalDate start, LocalDate end);

    long countByStatus(HrShiftAssignmentStatus status);
}
