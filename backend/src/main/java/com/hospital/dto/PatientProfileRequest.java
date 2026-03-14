package com.hospital.dto;

import com.hospital.enums.Gender;
import com.hospital.enums.RelationshipType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientProfileRequest {
    @NotBlank
    private String fullName;
    @NotNull
    private LocalDate dob;
    @NotNull
    private Gender gender;
    @NotBlank
    private String phone;
    private String cccd;
    private String address;
    private RelationshipType relationshipType;
    private Boolean isSelf;
    private String avatarUrl;
}
