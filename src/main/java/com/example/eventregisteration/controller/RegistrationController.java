package com.example.eventregisteration.controller;

import com.example.eventregisteration.dto.RegisterRequest;
import com.example.eventregisteration.dto.RegistrationResponse;
import com.example.eventregisteration.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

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
