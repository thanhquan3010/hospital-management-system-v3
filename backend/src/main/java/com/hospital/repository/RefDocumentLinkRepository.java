package com.hospital.repository;

import com.hospital.entity.RefDocumentLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefDocumentLinkRepository extends JpaRepository<RefDocumentLink, Long> {
    List<RefDocumentLink> findByDomainTypeAndDomainEntityIdOrderByCreatedAtDesc(String domainType, Long domainEntityId);
}
