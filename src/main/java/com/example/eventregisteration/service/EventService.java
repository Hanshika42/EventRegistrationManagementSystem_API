package com.example.eventregisteration.service;

import com.example.eventregisteration.dto.EventRequest;
import com.example.eventregisteration.dto.EventResponse;
import com.example.eventregisteration.entity.Event;
import com.example.eventregisteration.entity.RegistrationStatus;
import com.example.eventregisteration.entity.User;
import com.example.eventregisteration.exception.ResourceNotFoundException;
import com.example.eventregisteration.repository.EventRepository;
import com.example.eventregisteration.repository.RegistrationRepository;
import com.example.eventregisteration.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;

    public EventService(
            EventRepository eventRepository,
            RegistrationRepository registrationRepository,
            UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request, String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        Event event = new Event();
        event.setTitle(request.title().trim());
        event.setDescription(request.description() != null ? request.description().trim() : "");
        event.setLocation(request.location().trim());
        event.setEventDate(request.eventDate());
        event.setMaxCapacity(request.maxCapacity());
        event.setOrganizer(organizer);

        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
        return toResponse(event);
    }

    @Transactional
    public EventResponse updateEvent(Long id, EventRequest request, String organizerEmail) {
        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        long confirmedCount = registrationRepository.countByEventIdAndStatus(id, RegistrationStatus.CONFIRMED);
        if (request.maxCapacity() < confirmedCount) {
            throw new IllegalArgumentException(
                    "New capacity (" + request.maxCapacity() + ") cannot be less than confirmed registrations (" + confirmedCount + ")"
            );
        }

        event.setTitle(request.title().trim());
        event.setDescription(request.description() != null ? request.description().trim() : "");
        event.setLocation(request.location().trim());
        event.setEventDate(request.eventDate());
        event.setMaxCapacity(request.maxCapacity());

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }

    public EventResponse toResponse(Event event) {
        long confirmed = registrationRepository.countByEventIdAndStatus(event.getId(), RegistrationStatus.CONFIRMED);
        long remaining = Math.max(0L, event.getMaxCapacity() - confirmed);
        boolean open = remaining > 0;

        return new EventResponse(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getLocation(),
                event.getEventDate(),
                event.getMaxCapacity(),
                confirmed,
                remaining,
                open,
                event.getOrganizer().getId(),
                event.getOrganizer().getName()
        );
    }
}
