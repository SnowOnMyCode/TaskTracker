package com.lek.tasktracker.dto;

import java.time.LocalDateTime;

public record AttachmentResponse(
        Long id,
        String fileName,
        String contentType,
        Long fileSize,
        LocalDateTime uploadedAt
) {}