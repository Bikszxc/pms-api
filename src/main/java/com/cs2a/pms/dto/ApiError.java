package com.cs2a.pms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ApiError {
    private final int status;
    private final String error;     // e.g., "Bad Request"
    private final String message;   // developer-facing or user-friendly
    private final String path;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime timestamp;
}
