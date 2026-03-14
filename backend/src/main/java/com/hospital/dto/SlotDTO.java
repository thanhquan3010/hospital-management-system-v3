package com.hospital.dto;

import com.hospital.enums.SlotStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

@Data
@Builder
public class SlotDTO {
    private Long id;
    private Long scheduleId;
    private LocalTime slotStart;
    private LocalTime slotEnd;
    private Integer quota;
    private Integer bookedCount;
    private SlotStatus status;
}
