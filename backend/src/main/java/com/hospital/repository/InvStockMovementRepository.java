package com.hospital.repository;

import com.hospital.entity.InvStockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvStockMovementRepository extends JpaRepository<InvStockMovement, Long> {
    List<InvStockMovement> findTop20ByOrderByCreatedAtDesc();
}
