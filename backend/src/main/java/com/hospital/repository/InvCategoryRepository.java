package com.hospital.repository;

import com.hospital.entity.InvCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvCategoryRepository extends JpaRepository<InvCategory, Long> {
    List<InvCategory> findAllByOrderByNameAsc();
}
