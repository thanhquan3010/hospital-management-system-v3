package com.hospital.dto;

import com.hospital.enums.Gender;
import com.hospital.enums.RelationshipType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class PatientProfileDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private LocalDate dob;
    private Gender gender;
    private String phone;
    private String cccd;
    private String address;
    private RelationshipType relationshipType;
    private Boolean isSelf;
    private String avatarUrl;
}
