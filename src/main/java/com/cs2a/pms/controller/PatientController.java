package com.cs2a.pms.controller;

import com.cs2a.pms.domain.Patient;
import com.cs2a.pms.dto.*;
import com.cs2a.pms.events.QueueEventPublisher;
import com.cs2a.pms.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.cs2a.pms.dto.QueueEventDto.Type.*;

@RestController
@RequestMapping("/api")
public class PatientController {

    private final QueueService queueService;
    private final QueueEventPublisher publisher;

    public PatientController(QueueService queueService, QueueEventPublisher publisher) {
        this.queueService = queueService;
        this.publisher = publisher;
    }

    /** Register a new patient arrival. */
    @PostMapping("/patients")
    public ResponseEntity<PatientDto> create(@RequestBody @Valid CreatePatientRequest req) {
        int id = queueService.nextId();
        LocalDateTime arrival = (req.getArrival() != null) ? req.getArrival() : LocalDateTime.now();

        Patient p = new Patient(
                id,
                req.getFirstName(),
                req.getLastName(),
                req.getMiddleName(),
                req.getDob(),
                arrival,
                req.getSeverity()
        );

        queueService.arrive(p);

        PatientDto dto = PatientMapper.toDto(p);
        publisher.publish(QueueEventDto.<PatientDto>builder()
                .type(ARRIVED)
                .payload(dto)
                .timestamp(LocalDateTime.now())
                .build());

        return ResponseEntity.ok(dto);
    }

    /** Treat the next patient based on priority. */
    @PostMapping("/treat-next")
    public ResponseEntity<TreatResponse> treatNext() {
        var served = queueService.treatNext();
        if (served == null) {
            return ResponseEntity.noContent().build();
        }

        TreatResponse resp = TreatResponse.builder()
                .served(PatientMapper.toDto(served))
                .servedAt(LocalDateTime.now())
                .criticalSizeAfter(queueService.snapshotCritical().size())
                .normalSizeAfter(queueService.snapshotNormal().size())
                .build();

        publisher.publish(QueueEventDto.<TreatResponse>builder()
                .type(TREATED)
                .payload(resp)
                .timestamp(LocalDateTime.now())
                .build());

        return ResponseEntity.ok(resp);
    }

    /** Snapshot of both queues + topline metrics. */
    @GetMapping("/status")
    public ResponseEntity<StatusDto> status() {
        List<PatientDto> critical = queueService.snapshotCritical()
                .stream().map(PatientMapper::toDto).collect(Collectors.toList());
        List<PatientDto> normal = queueService.snapshotNormal()
                .stream().map(PatientMapper::toDto).collect(Collectors.toList());

        StatusDto dto = StatusDto.builder()
                .criticalQueue(critical)
                .normalQueue(normal)
                .totalServed(queueService.getTotalServed())
                .maxCriticalSize(queueService.getMaxCriticalSize())
                .maxNormalSize(queueService.getMaxNormalSize())
                .avgWaitMinutesBySeverity(queueService.avgWaitMinutesBySeverity())
                .build();

        return ResponseEntity.ok(dto);
    }
}
