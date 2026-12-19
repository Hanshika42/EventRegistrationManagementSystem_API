
package com.example.eventregisteration.controller;

import com.example.eventregisteration.dto.RegisterRequest;
import com.example.eventregisteration.dto.RegistrationResponse;
import com.example.eventregisteration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@SecurityRequirement(name = "bearerAuth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Registration created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid registration request"),
        @ApiResponse(responseCode = "401", description = "Authentication required"),
        @ApiResponse(responseCode = "403", description = "User access required"),
        @ApiResponse(responseCode = "404", description = "Event not found"),
        @ApiResponse(responseCode = "409", description = "Duplicate registration or event capacity full")
    })
    @PostMapping
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegisterRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationService.registerForEvent(request.eventId(), authentication.getName()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<RegistrationResponse>> myRegistrations(Authentication authentication) {
        return ResponseEntity.ok(registrationService.getMyRegistrations(authentication.getName()));
    }

    @GetMapping("/all")
    public ResponseEntity<List<RegistrationResponse>> allRegistrations() {
        return ResponseEntity.ok(registrationService.getAllRegistrations());
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<RegistrationResponse>> registrationsByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByEvent(eventId));
    }
}
