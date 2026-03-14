package com.hospital.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class PredictionStatsDTO {
    private long predictedPatientVolumeNextWeek;
    private long actualPatientVolumeLastWeek;
    private double growthTrendPercentage;
    private Map<String, Long> predictedVolumeByDepartment;
}
