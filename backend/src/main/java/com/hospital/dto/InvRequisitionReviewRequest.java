package com.hospital.dto;

import jakarta.validation.constraints.Min;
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
public class InvRequisitionReviewRequest {
    private String status;

    @Min(value = 1, message = "Approved quantity must be at least 1")
    private Integer quantityApproved;

    private String notes;
}
