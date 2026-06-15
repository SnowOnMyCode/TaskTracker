package com.lek.tasktracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProjectRequest(
        @NotBlank @Size(min = 3, max = 50) String name,
        @Size(max = 1000) String description
) {}
