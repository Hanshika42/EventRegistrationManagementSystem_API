package com.example.eventregisteration.service;

import com.example.eventregisteration.dto.EventRequest;
import com.example.eventregisteration.dto.EventResponse;
import com.example.eventregisteration.entity.Event;
import com.example.eventregisteration.entity.User;
import com.example.eventregisteration.exception.EventHasRegistrationsException;
import com.example.eventregisteration.exception.ResourceNotFoundException;
import com.example.eventregisteration.repository.EventRepository;
import com.example.eventregisteration.repository.RegistrationRepository;
import com.example.eventregisteration.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final SequenceGeneratorService sequenceGeneratorService;

    public EventService(EventRepository eventRepository,
                        RegistrationRepository registrationRepository,
                        UserRepository userRepository,
                        SequenceGeneratorService sequenceGeneratorService) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.sequenceGeneratorService = sequenceGeneratorService;
    }

    public EventResponse createEvent(EventRequest request, String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        Event event = new Event();
        event.setId(sequenceGeneratorService.generateSequence("events"));
        applyRequest(event, request);
        event.setOrganizerId(organizer.getId());

        return toResponse(eventRepository.save(event));
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public EventResponse getEventById(Long id) {
        Event event = findEvent(id);
        return toResponse(event);
    }

    public EventResponse updateEvent(Long id, EventRequest request, String organizerEmail) {
        Event event = findEvent(id);
        verifyOwnership(event, organizerEmail);

        if (request.maxCapacity() < event.getConfirmedCount()) {
            throw new IllegalArgumentException(
                "New capacity cannot be less than the number of confirmed registrations"
            );
        }

        applyRequest(event, request);
        return toResponse(eventRepository.save(event));
    }

    public void deleteEvent(Long id, String organizerEmail) {
        Event event = findEvent(id);
        verifyOwnership(event, organizerEmail);

        if (registrationRepository.countByEventId(id) > 0) {
            throw new EventHasRegistrationsException(
                "This event cannot be deleted because registrations already exist"
            );
        }

        eventRepository.delete(event);
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Event not found with id: " + id)
            );
    }

    private void verifyOwnership(Event event, String organizerEmail) {
        User organizer = userRepository.findById(event.getOrganizerId())
            .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        if (!organizer.getEmail().equalsIgnoreCase(organizerEmail)) {
            throw new AccessDeniedException(
                "You can manage only your own events"
            );
        }
    }

    private void applyRequest(Event event, EventRequest request) {
        event.setTitle(request.title().trim());
        event.setDescription(
            request.description() == null ? "" : request.description().trim()
        );
        event.setLocation(request.location().trim());
        event.setEventDate(request.eventDate());
        event.setMaxCapacity(request.maxCapacity());
    }

    private EventResponse toResponse(Event event) {
        User organizer = userRepository.findById(event.getOrganizerId())
            .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        long confirmed = event.getConfirmedCount();
        long remaining = Math.max(0L, event.getMaxCapacity() - confirmed);

        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),
            event.getLocation(),
            event.getEventDate(),
            event.getMaxCapacity(),
            confirmed,
            remaining,
            remaining > 0,
            organizer.getId(),
            organizer.getName()
        );
    }
}
