
package com.example.eventregisteration.controller;

import com.example.eventregisteration.dto.ErrorResponse;
import com.example.eventregisteration.dto.RegisterRequest;
import com.example.eventregisteration.dto.RegistrationResponse;
import com.example.eventregisteration.service.RegistrationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@SecurityRequirement(name = "bearerAuth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @Operation(summary = "Register for an event (USER only)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registration successful"),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid registration details",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Duplicate registration or event capacity reached",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
    })
    @PostMapping
    public ResponseEntity<RegistrationResponse> registerForEvent(
            @Valid @RequestBody RegisterRequest request,
            Authentication authentication) {

        RegistrationResponse response = registrationService.registerForEvent(
            request.eventId(),
            authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get registrations of the logged-in user (USER only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Registrations retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping("/my")
    public ResponseEntity<List<RegistrationResponse>> getMyRegistrations(
            Authentication authentication) {

        return ResponseEntity.ok(
            registrationService.getMyRegistrations(authentication.getName())
        );
    }

    @Operation(summary = "Get all registrations (ORGANIZER only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Registrations retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping("/all")
    public ResponseEntity<List<RegistrationResponse>> getAllRegistrations() {
        return ResponseEntity.ok(registrationService.getAllRegistrations());
    }

    @Operation(summary = "Get registrations for a specific event (ORGANIZER only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Registrations retrieved successfully"),
        @ApiResponse(
            responseCode = "404",
            description = "Event not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<RegistrationResponse>> getRegistrationsByEvent(
            @PathVariable Long eventId) {

        return ResponseEntity.ok(
            registrationService.getRegistrationsByEvent(eventId)
        );
    }
}
