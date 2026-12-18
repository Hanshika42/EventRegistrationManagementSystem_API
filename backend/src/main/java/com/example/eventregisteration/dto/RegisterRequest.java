package com.example.eventregisteration.dto;

import jakarta.validation.constraints.NotNull;

public record RegisterRequest(
    @NotNull Long eventId
) {}
