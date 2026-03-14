package com.hospital.repository;

import com.hospital.entity.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {
    List<LabResult> findByPatientProfileIdOrderByCreatedAtDesc(Long patientProfileId);

    List<LabResult> findByPatientProfileUserIdOrderByCreatedAtDesc(Long userId);

    List<LabResult> findByAppointmentId(Long appointmentId);

    List<LabResult> findByPatientProfileIdAndIsAbnormalTrue(Long patientProfileId);
}
