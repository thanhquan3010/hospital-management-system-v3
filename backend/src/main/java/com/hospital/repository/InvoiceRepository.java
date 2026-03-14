package com.hospital.repository;

import com.hospital.entity.Invoice;
import com.hospital.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByPatientProfileIdOrderByCreatedAtDesc(Long patientProfileId);

    List<Invoice> findByPatientProfileUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Invoice> findByAppointmentId(Long appointmentId);

    List<Invoice> findByStatus(InvoiceStatus status);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
}
