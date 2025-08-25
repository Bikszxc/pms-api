package com.cs2a.pms.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class QueueEventDto<T> {
    public enum Type { ARRIVED, TREATED, UPDATED }

    private final Type type;
    private final T payload;                 // e.g., PatientDto or StatusDto
    private final LocalDateTime timestamp;
}
