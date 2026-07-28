package com.karen.itsm.service;

import com.karen.itsm.dto.IncidentRequestDto;
import com.karen.itsm.dto.IncidentResponseDto;
import com.karen.itsm.entity.AuditLog;
import com.karen.itsm.entity.Incident;
import com.karen.itsm.entity.User;
import com.karen.itsm.enums.IncidentPriority;
import com.karen.itsm.enums.IncidentStatus;
import com.karen.itsm.exception.ResourceNotFoundException;
import com.karen.itsm.repository.AuditLogRepository;
import com.karen.itsm.repository.IncidentRepository;
import com.karen.itsm.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final SlaDeadlineCalculator slaDeadlineCalculator;

    public IncidentService(IncidentRepository incidentRepository,
                           UserRepository userRepository,
                           AuditLogRepository auditLogRepository,
                           SlaDeadlineCalculator slaDeadlineCalculator) {
        this.incidentRepository = incidentRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.slaDeadlineCalculator = slaDeadlineCalculator;
    }

    public IncidentResponseDto createIncident(IncidentRequestDto dto) {

        Incident incident = new Incident();
        incident.setTitle(dto.getTitle());
        incident.setDescription(dto.getDescription());
        incident.setPriority(dto.getPriority());
        incident.setStatus(IncidentStatus.OPEN);

        LocalDateTime now = LocalDateTime.now();
        incident.setCreatedAt(now);
        // Delegates to the business-hours-aware calculator instead of
        // flat plusHours() - a CRITICAL incident filed at 11pm Friday
        // no longer gets a deadline that silently passes over the
        // weekend with nobody working on it.
        incident.setSlaDeadline(slaDeadlineCalculator.calculateDeadline(dto.getPriority(), now));
        incident.setSlaBreached(false);

        if (dto.getAssignedToId() != null) {
            User user = userRepository.findById(dto.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "User not found with id: " + dto.getAssignedToId()));
            incident.setAssignedTo(user);
        }

        Incident saved = incidentRepository.save(incident);
        logAction("INCIDENT_CREATED", saved.getId(), "SYSTEM");

        return toResponseDto(saved);
    }

    public List<IncidentResponseDto> getAllIncidents() {
        return incidentRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public IncidentResponseDto assignIncident(Long incidentId, Long userId) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident not found with id: " + incidentId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        incident.setAssignedTo(user);
        Incident updated = incidentRepository.save(incident);

        logAction("INCIDENT_ASSIGNED", updated.getId(), user.getUsername());

        return toResponseDto(updated);
    }

    public IncidentResponseDto updateIncidentStatus(Long incidentId, IncidentStatus status) {

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Incident not found with id: " + incidentId));

        incident.setStatus(status);
        Incident updated = incidentRepository.save(incident);

        logAction("STATUS_UPDATED", updated.getId(), "SYSTEM");

        return toResponseDto(updated);
    }

    public List<IncidentResponseDto> getIncidentsByStatus(IncidentStatus status) {
        return incidentRepository.findByStatus(status).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<IncidentResponseDto> getIncidentsByPriority(IncidentPriority priority) {
        return incidentRepository.findByPriority(priority).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<IncidentResponseDto> getIncidentsByAssignedUser(Long userId) {
        return incidentRepository.findByAssignedToId(userId).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    private void logAction(String action, Long incidentId, String user) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setIncidentId(incidentId);
        log.setPerformedBy(user);
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    private IncidentResponseDto toResponseDto(Incident incident) {
        String assignedUsername = incident.getAssignedTo() != null
                ? incident.getAssignedTo().getUsername()
                : null;

        return new IncidentResponseDto(
                incident.getId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getStatus(),
                incident.getPriority(),
                assignedUsername,
                incident.getCreatedAt(),
                incident.getSlaDeadline(),
                incident.getSlaBreached()
        );
    }
}