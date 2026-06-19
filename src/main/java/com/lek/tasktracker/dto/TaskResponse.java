package com.lek.tasktracker.dto;

import com.lek.tasktracker.enums.Priority;
import com.lek.tasktracker.enums.Status;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Status status,
        Priority priority,
        LocalDate dueDate,
        Long projectId,
        String projectName,
        Long assigneeId,
        String assigneeUsername,
        LocalDateTime createdAt
) {}