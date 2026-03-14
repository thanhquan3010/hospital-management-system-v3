package com.hospital.dto;

import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class AppointmentDTO {
    private Long id;
    private Long patientProfileId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String doctorSpecialty;
    private Long departmentId;
    private String departmentName;
    private Long slotId;
    private LocalTime slotStart;
    private LocalTime slotEnd;
    private LocalDate appointmentDate;
    private String bookingCode;
    private String reason;
    private AppointmentStatus status;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
}
