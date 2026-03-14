package com.hospital.entity;

import com.hospital.enums.Gender;
import com.hospital.enums.RelationshipType;
import com.hospital.persistence.GenderConverter;
import com.hospital.persistence.RelationshipTypeConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "patient_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dob;

    @Column(nullable = false)
    @Convert(converter = GenderConverter.class)
    private Gender gender;

    @Column(nullable = false)
    private String phone;

    private String cccd;

    private String address;

    @Column(nullable = false)
    @Convert(converter = RelationshipTypeConverter.class)
    private RelationshipType relationshipType;

    @Column(nullable = false)
    private Boolean isSelf;

    private String avatarUrl;
}
