package com.hospital.repository;

import com.hospital.entity.QueueTicket;
import com.hospital.enums.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface QueueTicketRepository extends JpaRepository<QueueTicket, Long> {
    List<QueueTicket> findByDepartmentIdAndQueueDateOrderByQueueNumberAsc(Long departmentId, LocalDate queueDate);

    List<QueueTicket> findByDepartmentIdAndQueueDateAndStatusOrderByQueueNumberAsc(
            Long departmentId, LocalDate queueDate, QueueStatus status);

    Optional<QueueTicket> findByAppointmentIdAndQueueDate(Long appointmentId, LocalDate queueDate);

    @Query("SELECT COALESCE(MAX(q.queueNumber), 0) FROM QueueTicket q WHERE q.department.id = :departmentId AND q.queueDate = :queueDate")
    int findMaxQueueNumberByDepartmentAndDate(Long departmentId, LocalDate queueDate);

    long countByDepartmentIdAndQueueDateAndStatus(Long departmentId, LocalDate queueDate, QueueStatus status);
}
