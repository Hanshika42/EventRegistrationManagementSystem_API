package com.example.eventregisteration.dto;

import com.example.eventregisteration.entity.RegistrationStatus;
import java.time.Instant;

public record RegistrationResponse(
    Long id,
    Long eventId,
    String eventTitle,
    Long userId,
    String userName,
    String userEmail,
    RegistrationStatus status,
    Instant registeredAt
) {}
