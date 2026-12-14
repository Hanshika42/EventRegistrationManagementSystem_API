package com.example.eventregisteration.dto;

import java.time.LocalDateTime;

public record EventResponse(
    Long id,
    String title,
    String description,
    String location,
    LocalDateTime eventDate,
    int maxCapacity,
    long registeredCount,
    long remainingCapacity,
    boolean registrationOpen,
    Long organizerId,
    String organizerName
) {}
