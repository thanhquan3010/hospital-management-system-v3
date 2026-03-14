package com.hospital.repository;

import com.hospital.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatientProfileIdOrderByCreatedAtDesc(Long patientProfileId);

    List<MedicalRecord> findByPatientProfileUserIdOrderByCreatedAtDesc(Long userId);

    List<MedicalRecord> findByAppointmentId(Long appointmentId);

    Optional<MedicalRecord> findFirstByAppointmentIdOrderByCreatedAtDesc(Long appointmentId);

    List<MedicalRecord> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
}
