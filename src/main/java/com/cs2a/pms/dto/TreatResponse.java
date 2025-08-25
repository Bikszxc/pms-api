package com.cs2a.pms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class TreatResponse {
    private final PatientDto served;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime servedAt;

    private final int criticalSizeAfter;
    private final int normalSizeAfter;
}
