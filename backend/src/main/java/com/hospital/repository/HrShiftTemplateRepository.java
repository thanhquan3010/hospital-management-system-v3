package com.hospital.repository;

import com.hospital.entity.HrShiftTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HrShiftTemplateRepository extends JpaRepository<HrShiftTemplate, Long> {
    List<HrShiftTemplate> findAllByOrderByNameAsc();
}
