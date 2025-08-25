package com.cs2a.pms.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
public class StatusDto {
    private final List<PatientDto> criticalQueue;
    private final List<PatientDto> normalQueue;

    // Optional topline metrics (you can trim/add as needed)
    private final int totalServed;
    private final int maxCriticalSize;
    private final int maxNormalSize;

    /**
     * e.g., { "1": 2.5, "2": 4.1, ... }  minutes
     * Use Integer keys (1..5) or strings—React won’t mind either.
     */
    private final Map<Integer, Double> avgWaitMinutesBySeverity;
}
