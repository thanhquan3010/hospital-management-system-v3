package com.hospital.repository;

import com.hospital.entity.HrLeaveRequest;
import com.hospital.enums.HrLeaveRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HrLeaveRequestRepository extends JpaRepository<HrLeaveRequest, Long> {
    List<HrLeaveRequest> findAllByOrderByCreatedAtDesc();

    long countByStatus(HrLeaveRequestStatus status);
}
