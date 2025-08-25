package com.cs2a.pms.dto;

import com.cs2a.pms.domain.Severity;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePatientRequest {

    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String middleName; // optional

    @NotNull
    @Past
    @JsonFormat(pattern = "yyyy-MM-dd") // e.g., "2002-10-31"
    private LocalDate dob;

    /**
     * Accepts 1..5 because Severity has @JsonCreator.
     * Example JSON: { "severity": 2 }
     */
    @NotNull
    private Severity severity;

    /**
     * Optional. If omitted, server will set to now.
     * If you want to force server-controlled time, remove this field.
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime arrival;
}