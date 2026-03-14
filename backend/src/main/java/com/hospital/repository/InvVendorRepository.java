package com.hospital.repository;

import com.hospital.entity.InvVendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvVendorRepository extends JpaRepository<InvVendor, Long> {
    List<InvVendor> findAllByOrderByNameAsc();
}
