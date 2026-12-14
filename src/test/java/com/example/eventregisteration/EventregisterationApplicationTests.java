package com.example.eventregisteration;

import com.example.eventregisteration.dto.SignupRequest;
import com.example.eventregisteration.entity.Role;
import com.example.eventregisteration.entity.User;
import com.example.eventregisteration.repository.UserRepository;
import com.example.eventregisteration.security.JwtService;
import com.example.eventregisteration.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventregisterationApplicationTests {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @InjectMocks AuthService authService;

    @Test
    void publicSignupAlwaysCreatesUserRole() {
        SignupRequest request = new SignupRequest("Test User", "TEST@example.com", "password123");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });
        when(jwtService.generateToken("test@example.com", "USER")).thenReturn("test.jwt.token");

        var response = authService.signup(request);

        assertEquals(Role.USER, response.role());
        assertEquals("test@example.com", response.email());
        verify(userRepository).saveAndFlush(argThat(user -> user.getRole() == Role.USER));
    }

    @Test
    void signupRejectsExistingEmail() {
        SignupRequest request = new SignupRequest("Test User", "test@example.com", "password123");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> authService.signup(request));
        verify(userRepository, never()).saveAndFlush(any());
    }
}
