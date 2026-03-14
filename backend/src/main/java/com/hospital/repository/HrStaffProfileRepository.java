package com.hospital.repository;

import com.hospital.entity.HrStaffProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HrStaffProfileRepository extends JpaRepository<HrStaffProfile, Long> {
    List<HrStaffProfile> findAllByOrderByFullNameAsc();
}
