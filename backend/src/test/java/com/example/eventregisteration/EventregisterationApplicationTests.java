package com.example.eventregisteration;

import com.example.eventregisteration.dto.AuthResponse;
import com.example.eventregisteration.dto.SignupRequest;
import com.example.eventregisteration.entity.Role;
import com.example.eventregisteration.entity.User;
import com.example.eventregisteration.repository.UserRepository;
import com.example.eventregisteration.security.JwtService;
import com.example.eventregisteration.service.AuthService;
import com.example.eventregisteration.service.SequenceGeneratorService;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EventregisterationApplicationTests {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private SequenceGeneratorService sequenceGeneratorService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        jwtService = mock(JwtService.class);
        sequenceGeneratorService = mock(SequenceGeneratorService.class);

        authService = new AuthService(
                userRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                sequenceGeneratorService
        );
    }

    @Test
    void signupShouldCreateUser() {
        SignupRequest request = new SignupRequest(
                "Test User",
                "test@example.com",
                "password123"
        );

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(sequenceGeneratorService.generateSequence("users")).thenReturn(10L);
        when(jwtService.generateToken("test@example.com", "USER"))
                .thenReturn("test-jwt-token");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return user;
        });

        AuthResponse result = authService.signup(request);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.token());
        assertEquals("Bearer", result.tokenType());
        assertEquals(10L, result.userId());
        assertEquals("Test User", result.name());
        assertEquals("test@example.com", result.email());
        assertEquals(Role.USER, result.role());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void signupShouldNormalizeEmail() {
        SignupRequest request = new SignupRequest(
                "Test User",
                "  TEST@EXAMPLE.COM  ",
                "password123"
        );

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(sequenceGeneratorService.generateSequence("users")).thenReturn(11L);
        when(jwtService.generateToken("test@example.com", "USER"))
                .thenReturn("test-jwt-token");

        when(userRepository.save(any(User.class))).thenAnswer(invocation ->
                invocation.getArgument(0));

        AuthResponse result = authService.signup(request);

        assertEquals("test@example.com", result.email());
    }

    @Test
    void signupShouldRejectExistingEmail() {
        SignupRequest request = new SignupRequest(
                "Test User",
                "test@example.com",
                "password123"
        );

        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                authService.signup(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signupShouldHandleDuplicateKeyRace() {
        SignupRequest request = new SignupRequest(
                "Test User",
                "test@example.com",
                "password123"
        );

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(sequenceGeneratorService.generateSequence("users")).thenReturn(12L);

        when(userRepository.save(any(User.class))).thenThrow(
                new DuplicateKeyException("Duplicate email")
        );

        assertThrows(IllegalArgumentException.class, () ->
                authService.signup(request)
        );
    }
}