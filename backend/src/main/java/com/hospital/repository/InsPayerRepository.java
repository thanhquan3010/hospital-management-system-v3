package com.hospital.repository;

import com.hospital.entity.InsPayer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InsPayerRepository extends JpaRepository<InsPayer, Long> {
    List<InsPayer> findAllByOrderByNameAsc();
}
