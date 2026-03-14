package com.hospital.dto;

import com.hospital.enums.PointAction;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PointTransactionDTO {
    private Long id;
    private Long loyaltyAccountId;
    private PointAction action;
    private Integer points;
    private String description;
    private LocalDateTime createdAt;
}
