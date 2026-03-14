package com.hospital.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorUtilizationDTO {
    private Long doctorId;
    private String doctorName;
    private String departmentName;
    private long totalAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long noShowAppointments;
    private double utilizationRate;
    private BigDecimal revenue;
}
