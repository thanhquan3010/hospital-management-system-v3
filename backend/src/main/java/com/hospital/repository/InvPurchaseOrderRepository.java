package com.hospital.repository;

import com.hospital.entity.InvPurchaseOrder;
import com.hospital.enums.InvPurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvPurchaseOrderRepository extends JpaRepository<InvPurchaseOrder, Long> {
    List<InvPurchaseOrder> findAllByOrderByCreatedAtDesc();

    long countByStatus(InvPurchaseOrderStatus status);
}
