package com.karen.itsm.dto;

import com.karen.itsm.enums.IncidentPriority;
import com.karen.itsm.enums.IncidentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class IncidentResponseDto {

    private Long id;
    private String title;
    private String description;
    private IncidentStatus status;
    private IncidentPriority priority;

    // Flattened instead of exposing the whole User entity (and its password)
    private String assignedToUsername;

    private LocalDateTime createdAt;
    private LocalDateTime slaDeadline;
    private Boolean slaBreached;
}