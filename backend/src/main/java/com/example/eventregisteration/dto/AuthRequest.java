package com.example.eventregisteration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRequest(

    @NotBlank
    @Email
    @Schema(
        description = "User's registered email address",
        example = "user@example.com",
        format = "email"
    )
    String email,

    @NotBlank
    @Schema(
        description = "User's password",
        example = "Password123"
    )
    String password

) {}
