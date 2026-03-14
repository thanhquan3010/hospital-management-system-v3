package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drug_interactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrugInteraction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String drug1Name;

    @Column(nullable = false)
    private String drug2Name;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false, length = 1000)
    private String description;
}
