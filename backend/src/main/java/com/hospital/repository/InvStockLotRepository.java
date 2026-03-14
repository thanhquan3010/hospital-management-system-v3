package com.hospital.repository;

import com.hospital.entity.InvStockLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvStockLotRepository extends JpaRepository<InvStockLot, Long> {
    List<InvStockLot> findAllByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(l.quantityOnHand), 0) from InvStockLot l")
    long sumQuantityOnHand();

    @Query("""
            select count(l)
            from InvStockLot l
            where l.quantityOnHand > 0
              and l.quantityOnHand <= l.item.reorderPoint
            """)
    long countLowStockLots();

    @Query("""
            select count(l)
            from InvStockLot l
            where l.expiryDate is not null
              and l.quantityOnHand > 0
              and l.expiryDate between :today and :threshold
            """)
    long countNearExpiryLots(LocalDate today, LocalDate threshold);

    @Query("""
            select l
            from InvStockLot l
            where l.item.id = :itemId
              and l.quantityOnHand > 0
              and (:facilityId is null or l.facility.id = :facilityId)
            order by case when l.expiryDate is null then 1 else 0 end, l.expiryDate asc, l.createdAt asc
            """)
    List<InvStockLot> findAllocatableLots(@Param("itemId") Long itemId, @Param("facilityId") Long facilityId);

    Optional<InvStockLot> findByItemIdAndFacilityIdAndBatchNumberAndExpiryDate(
            Long itemId,
            Long facilityId,
            String batchNumber,
            LocalDate expiryDate);
}
