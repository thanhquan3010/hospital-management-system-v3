package com.hospital.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SymptomCheckRequest {
    @NotEmpty(message = "At least one symptom is required")
    private List<String> symptoms;

    @NotBlank(message = "Body area is required")
    private String bodyArea;

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age must be valid")
    private Integer age;

    @NotBlank(message = "Gender is required")
    private String gender;
}
