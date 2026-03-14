package com.hospital.dto;

import com.hospital.enums.LoyaltyTier;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoyaltyAccountDTO {
    private Long id;
    private Long userId;
    private Integer totalPoints;
    private LoyaltyTier currentTier;
    private Integer streakCount;
    private String referralCode;
    private Integer nextTierThreshold;
}
