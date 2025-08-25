package com.cs2a.pms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.cs2a.pms.domain.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class PatientDto {
    private final int id;

    private final String firstName;
    private final String middleName; // may be null
    private final String lastName;
    private final String fullName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private final LocalDate dob;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime arrival;

    /**
     * Will serialize to a number (1..5) because Severity has @JsonValue on getLevel().
     */
    private final Severity severity;

    public static PatientDto from(Patient p) {
        return PatientDto.builder()
                .id(p.getId())
                .firstName(p.getFirstName())
                .middleName(p.getMiddleName())
                .lastName(p.getLastName())
                .fullName(p.fullName())
                .dob(p.getDob())
                .arrival(p.getArrival())
                .severity(p.getSeverity())
                .build();
    }
}
