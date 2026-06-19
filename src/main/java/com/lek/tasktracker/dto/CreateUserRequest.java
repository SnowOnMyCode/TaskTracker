package com.lek.tasktracker.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @Schema(description = "Unique username, min 3 chars", example = "lek")
    @NotBlank @Size(min=3) String username,
    @Schema(description = "Valid email address", example = "lek@example.com")
    @NotBlank @Email String email,
    @Schema(description = "Password, min 8 chars", example = "password123")
    @NotBlank @Size(min=8) String password
){}
