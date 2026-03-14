package com.hospital.repository;

import com.hospital.entity.RxDispense;
import com.hospital.enums.RxDispenseStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RxDispenseRepository extends JpaRepository<RxDispense, Long> {
    @Override
    @EntityGraph(attributePaths = {
            "prescription",
            "prescription.appointment",
            "prescription.patientProfile",
            "prescription.patientProfile.user",
            "prescription.doctor",
            "items",
            "processedBy"
    })
    Optional<RxDispense> findById(Long id);

    @EntityGraph(attributePaths = {
            "prescription",
            "prescription.appointment",
            "prescription.patientProfile",
            "prescription.patientProfile.user",
            "prescription.doctor",
            "items",
            "processedBy"
    })
    List<RxDispense> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {
            "prescription",
            "prescription.appointment",
            "prescription.patientProfile",
            "prescription.patientProfile.user",
            "prescription.doctor",
            "items",
            "processedBy"
    })
    List<RxDispense> findByStatusOrderByCreatedAtAsc(RxDispenseStatus status);

    Optional<RxDispense> findByPrescriptionId(Long prescriptionId);

    boolean existsByPrescriptionId(Long prescriptionId);

    long countByStatus(RxDispenseStatus status);
}
