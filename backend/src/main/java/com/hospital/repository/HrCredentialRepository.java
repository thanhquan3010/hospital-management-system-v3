package com.hospital.repository;

import com.hospital.entity.HrCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HrCredentialRepository extends JpaRepository<HrCredential, Long> {
    List<HrCredential> findAllByOrderByExpiryDateAsc();

    long countByExpiryDateLessThanEqual(LocalDate date);

    List<HrCredential> findByStaffProfileId(Long staffProfileId);
}
