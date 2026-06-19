package com.lek.tasktracker.dto;

import com.lek.tasktracker.enums.Priority;
import com.lek.tasktracker.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTaskRequest(
        @NotBlank @Size(min = 3, max = 100) String title,
        @Size(max = 1000) String description,
        @NotNull Status status,
        @NotNull Priority priority,
        LocalDate dueDate,
        Long assigneeId
) {}