package com.hospital.repository;

import com.hospital.entity.DrugInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DrugInteractionRepository extends JpaRepository<DrugInteraction, Long> {
    @Query("SELECT d FROM DrugInteraction d WHERE " +
            "(LOWER(d.drug1Name) = LOWER(:drug1) AND LOWER(d.drug2Name) = LOWER(:drug2)) OR " +
            "(LOWER(d.drug1Name) = LOWER(:drug2) AND LOWER(d.drug2Name) = LOWER(:drug1))")
    List<DrugInteraction> findInteractionBetween(String drug1, String drug2);

    @Query("SELECT d FROM DrugInteraction d WHERE LOWER(d.drug1Name) = LOWER(:drugName) OR LOWER(d.drug2Name) = LOWER(:drugName)")
    List<DrugInteraction> findByDrugName(String drugName);
}
