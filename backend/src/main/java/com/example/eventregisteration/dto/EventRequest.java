package com.example.eventregisteration.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record EventRequest(
    @NotBlank String title,
    String description,
    @NotBlank String location,
    @NotNull @Future LocalDateTime eventDate,
    @Min(1) int maxCapacity
) {}
