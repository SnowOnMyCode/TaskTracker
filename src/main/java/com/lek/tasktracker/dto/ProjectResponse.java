package com.lek.tasktracker.dto;

import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        Long ownerId,
        String ownerUsername,
        LocalDateTime createdAt
) {
}
