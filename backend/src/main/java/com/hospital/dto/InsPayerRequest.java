package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsPayerRequest {
    @NotBlank(message = "Payer name is required")
    private String name;

    @NotBlank(message = "Payer code is required")
    private String payerCode;

    private String contactPhone;

    private String contactEmail;
}
