package com.example.eventregisteration.service;

import com.example.eventregisteration.dto.RegistrationResponse;
import com.example.eventregisteration.entity.Event;
import com.example.eventregisteration.entity.Registration;
import com.example.eventregisteration.entity.RegistrationStatus;
import com.example.eventregisteration.entity.User;
import com.example.eventregisteration.exception.CapacityFullException;
import com.example.eventregisteration.exception.DuplicateRegistrationException;
import com.example.eventregisteration.exception.ResourceNotFoundException;
import com.example.eventregisteration.repository.EventRepository;
import com.example.eventregisteration.repository.RegistrationRepository;
import com.example.eventregisteration.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RegistrationResponse registerForEvent(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (registrationRepository.existsByEventIdAndUserIdAndStatus(
                eventId, user.getId(), RegistrationStatus.CONFIRMED)) {
            throw new DuplicateRegistrationException("You are already registered for this event");
        }

        long confirmedCount = registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.CONFIRMED);
        if (confirmedCount >= event.getMaxCapacity()) {
            throw new CapacityFullException("Event registration is closed: maximum capacity reached");
        }

        Registration registration = new Registration();
        registration.setEvent(event);
        registration.setUser(user);
        registration.setStatus(RegistrationStatus.CONFIRMED);

        Registration saved = registrationRepository.save(registration);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getMyRegistrations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return registrationRepository.findByUserIdOrderByRegisteredAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getAllRegistrations() {
        return registrationRepository.findAllByOrderByRegisteredAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getRegistrationsByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event not found with id: " + eventId);
        }
        return registrationRepository.findByEventIdOrderByRegisteredAtDesc(eventId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RegistrationResponse toResponse(Registration reg) {
        return new RegistrationResponse(
                reg.getId(),
                reg.getEvent().getId(),
                reg.getEvent().getTitle(),
                reg.getUser().getId(),
                reg.getUser().getName(),
                reg.getUser().getEmail(),
                reg.getStatus(),
                reg.getRegisteredAt()
        );
    }
}
