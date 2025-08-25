package com.cs2a.pms.dto;

import com.cs2a.pms.domain.Patient;

public final class PatientMapper {
    private PatientMapper() {}

    public static PatientDto toDto(Patient p) {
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
