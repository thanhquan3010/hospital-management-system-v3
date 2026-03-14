package com.hospital.repository;

import com.hospital.entity.InvItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvItemRepository extends JpaRepository<InvItem, Long> {
    List<InvItem> findAllByOrderByNameAsc();
}
