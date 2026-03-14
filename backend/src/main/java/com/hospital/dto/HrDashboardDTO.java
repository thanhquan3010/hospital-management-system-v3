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
public class HrDashboardDTO {
    private long staffProfiles;
    private long expiringCredentials;
    private long shiftsThisWeek;
    private long swapRequests;
    private long leavePending;
}
