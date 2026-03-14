package com.hospital.dto;

import com.hospital.enums.QueueStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueTicketDTO {
    private Long id;
    private Long appointmentId;
    private String patientName;
    private String departmentName;
    private Long departmentId;
    private String doctorName;
    private Integer queueNumber;
    private QueueStatus status;
    private Integer estimatedWaitMinutes;
    private Integer positionInQueue;
    private LocalDateTime calledAt;
    private LocalDateTime servedAt;
    private LocalDateTime createdAt;
}
