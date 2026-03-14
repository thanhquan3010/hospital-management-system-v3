package com.hospital.repository;

import com.hospital.entity.RxStockMovement;
import com.hospital.enums.RxStockMovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RxStockMovementRepository extends JpaRepository<RxStockMovement, Long> {
    List<RxStockMovement> findTop20ByOrderByCreatedAtDesc();

    List<RxStockMovement> findTop20ByMovementTypeOrderByCreatedAtDesc(RxStockMovementType movementType);
}
