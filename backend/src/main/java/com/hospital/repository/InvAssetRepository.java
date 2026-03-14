package com.hospital.repository;

import com.hospital.entity.InvAsset;
import com.hospital.enums.InvAssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InvAssetRepository extends JpaRepository<InvAsset, Long> {
    List<InvAsset> findAllByOrderByCreatedAtDesc();

    long countByStatus(InvAssetStatus status);

    long countByNextMaintenanceDateLessThanEqual(LocalDate dueDate);
}
