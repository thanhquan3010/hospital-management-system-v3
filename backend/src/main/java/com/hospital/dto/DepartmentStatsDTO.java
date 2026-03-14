package com.hospital.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentStatsDTO {
    private Long departmentId;
    private String departmentName;
    private long totalDoctors;
    private long totalAppointments;
    private long completedAppointments;
    private double avgAppointmentsPerDay;
    private BigDecimal revenue;
}
