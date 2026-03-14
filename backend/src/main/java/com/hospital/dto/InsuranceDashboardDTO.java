package com.hospital.dto;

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
public class InsuranceDashboardDTO {
    private long payers;
    private long activePolicies;
    private long eligibilityChecks;
    private long pendingPriorAuths;
    private long approvedPriorAuths;
    private long readyClaims;
    private long submittedClaims;
    private long openDenials;
}
