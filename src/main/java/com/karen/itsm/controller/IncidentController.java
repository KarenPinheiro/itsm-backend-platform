package com.karen.itsm.controller;

import com.karen.itsm.dto.IncidentRequestDto;
import com.karen.itsm.dto.IncidentResponseDto;
import com.karen.itsm.enums.IncidentPriority;
import com.karen.itsm.enums.IncidentStatus;
import com.karen.itsm.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    public IncidentResponseDto createIncident(@Valid @RequestBody IncidentRequestDto dto) {
        return incidentService.createIncident(dto);
    }

    @GetMapping
    public List<IncidentResponseDto> getAllIncidents() {
        return incidentService.getAllIncidents();
    }

    @PutMapping("/{incidentId}/assign/{userId}")
    public IncidentResponseDto assignIncident(@PathVariable Long incidentId,
                                              @PathVariable Long userId) {
        return incidentService.assignIncident(incidentId, userId);
    }

    @PutMapping("/{incidentId}/status")
    public IncidentResponseDto updateStatus(@PathVariable Long incidentId,
                                            @RequestParam IncidentStatus status) {
        return incidentService.updateIncidentStatus(incidentId, status);
    }

    @GetMapping("/status/{status}")
    public List<IncidentResponseDto> getByStatus(@PathVariable IncidentStatus status) {
        return incidentService.getIncidentsByStatus(status);
    }

    @GetMapping("/priority/{priority}")
    public List<IncidentResponseDto> getByPriority(@PathVariable IncidentPriority priority) {
        return incidentService.getIncidentsByPriority(priority);
    }

    @GetMapping("/assigned/{userId}")
    public List<IncidentResponseDto> getByAssignedUser(@PathVariable Long userId) {
        return incidentService.getIncidentsByAssignedUser(userId);
    }
}