package com.hospital.repository;

import com.hospital.entity.InvMaintenanceSchedule;
import com.hospital.enums.InvMaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvMaintenanceScheduleRepository extends JpaRepository<InvMaintenanceSchedule, Long> {
    List<InvMaintenanceSchedule> findAllByOrderByDueDateAsc();

    long countByStatus(InvMaintenanceStatus status);
}
