package com.hospital.dto;

import com.hospital.enums.RxDispenseStatus;
import jakarta.validation.constraints.NotNull;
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
public class PharmacyDispenseStatusUpdateRequest {
    @NotNull
    private RxDispenseStatus status;

    private String notes;
}
