package com.hospital.repository;

import com.hospital.entity.RxInventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RxInventoryBatchRepository extends JpaRepository<RxInventoryBatch, Long> {
    List<RxInventoryBatch> findAllByOrderByExpiryDateAscCreatedAtDesc();

    @Query("select count(b) from RxInventoryBatch b where b.quantityOnHand > 0 and b.quantityOnHand <= b.lowStockThreshold")
    long countLowStockBatches();

    @Query("select count(b) from RxInventoryBatch b where b.quantityOnHand > 0 and b.expiryDate between :today and :threshold")
    long countNearExpiryBatches(@Param("today") LocalDate today, @Param("threshold") LocalDate threshold);

    @Query("select count(b) from RxInventoryBatch b where b.quantityOnHand > 0 and b.expiryDate < :today")
    long countExpiredBatches(@Param("today") LocalDate today);

    @Query("select coalesce(sum(b.quantityOnHand), 0) from RxInventoryBatch b")
    long sumQuantityOnHand();

    @Query("""
            select b
            from RxInventoryBatch b
            where b.medication.id = :medicationId
              and b.quantityOnHand > 0
              and b.expiryDate >= :today
              and (:facilityId is null or b.facility.id = :facilityId)
            order by b.expiryDate asc, b.createdAt asc
            """)
    List<RxInventoryBatch> findAllocatableBatches(@Param("medicationId") Long medicationId,
                                                  @Param("facilityId") Long facilityId,
                                                  @Param("today") LocalDate today);

    Optional<RxInventoryBatch> findByMedicationIdAndFacilityIdAndBatchNumberAndExpiryDate(
            Long medicationId,
            Long facilityId,
            String batchNumber,
            LocalDate expiryDate);
}
