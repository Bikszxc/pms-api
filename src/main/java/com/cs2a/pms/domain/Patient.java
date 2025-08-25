package com.cs2a.pms.domain;

import lombok.Getter;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@EqualsAndHashCode(of = "id")
@ToString
public class Patient {
    private final int id;
    private final String firstName;
    private final String lastName;
    private final String middleName;
    private final LocalDate dob;
    private final LocalDateTime arrival;
    private final Severity severity;

    public Patient(int id,
                   String firstName,
                   String lastName,
                   String middleName,
                   LocalDate dob,
                   LocalDateTime arrival,
                   Severity severity) {

        this.id = id;
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName  = Objects.requireNonNull(lastName, "lastName");
        this.middleName = middleName;
        this.dob = Objects.requireNonNull(dob, "dob");
        this.arrival = (arrival != null) ? arrival : LocalDateTime.now();
        this.severity = Objects.requireNonNull(severity, "severity");

    }

    public String fullName() {
        return (middleName == null || middleName.isBlank())
                ? firstName + " " + lastName
                : firstName + " " + middleName + " " + lastName;
    }
}
