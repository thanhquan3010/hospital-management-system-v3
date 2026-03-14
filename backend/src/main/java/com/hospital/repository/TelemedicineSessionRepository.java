package com.hospital.repository;

import com.hospital.entity.TelemedicineSession;
import com.hospital.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TelemedicineSessionRepository extends JpaRepository<TelemedicineSession, Long> {
    List<TelemedicineSession> findByDoctorIdOrderByScheduledAtDesc(Long doctorId);

    List<TelemedicineSession> findByPatientProfileIdOrderByScheduledAtDesc(Long patientProfileId);

    List<TelemedicineSession> findByAppointmentId(Long appointmentId);

    List<TelemedicineSession> findByStatus(SessionStatus status);
}
