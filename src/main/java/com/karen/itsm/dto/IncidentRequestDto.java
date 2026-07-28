package com.karen.itsm.dto;

import com.karen.itsm.enums.IncidentPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IncidentRequestDto {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Priority is required")
    private IncidentPriority priority;

    // Optional: caller may assign on creation, or leave unassigned
    private Long assignedToId;
}