package com.example.eventregisteration.dto;

import com.example.eventregisteration.entity.Role;

public record AuthResponse(
    String token,
    String tokenType,
    Long userId,
    String name,
    String email,
    Role role
) {}
