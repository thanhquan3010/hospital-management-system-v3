package com.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class ScheduleDTO {
    private Long id;
    private Long doctorId;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxPatients;
    private Boolean isActive;
    // Slots included if fetched together
    private List<SlotDTO> slots;
}
