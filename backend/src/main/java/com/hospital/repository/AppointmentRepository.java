package com.hospital.repository;

import com.hospital.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientProfileUserId(Long userId);

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findBySlotId(Long slotId);

    List<Appointment> findByDoctorUserIdAndPatientProfileId(Long doctorUserId, Long patientProfileId);
}
