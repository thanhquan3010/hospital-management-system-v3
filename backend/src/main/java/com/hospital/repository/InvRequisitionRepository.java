package com.hospital.repository;

import com.hospital.entity.InvRequisition;
import com.hospital.enums.InvRequisitionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvRequisitionRepository extends JpaRepository<InvRequisition, Long> {
    List<InvRequisition> findAllByOrderByCreatedAtDesc();

    long countByStatus(InvRequisitionStatus status);
}
