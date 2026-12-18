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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final MongoTemplate mongoTemplate;

    public RegistrationService(RegistrationRepository registrationRepository,
                               EventRepository eventRepository,
                               UserRepository userRepository,
                               SequenceGeneratorService sequenceGeneratorService,
                               MongoTemplate mongoTemplate) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.sequenceGeneratorService = sequenceGeneratorService;
        this.mongoTemplate = mongoTemplate;
    }

    public RegistrationResponse registerForEvent(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Event existingEvent = eventRepository.findById(eventId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Event not found with id: " + eventId)
            );

        if (registrationRepository.existsByEventIdAndUserId(eventId, user.getId())) {
            throw new DuplicateRegistrationException(
                "You are already registered for this event"
            );
        }

        // Atomically reserve one seat. Concurrent requests cannot reserve
        // more seats than the capacity observed for this event.
        Query reservationQuery = Query.query(
            where("_id").is(eventId)
                .and("confirmedCount").lt(existingEvent.getMaxCapacity())
        );

        Event reservedEvent = mongoTemplate.findAndModify(
            reservationQuery,
            new Update().inc("confirmedCount", 1),
            FindAndModifyOptions.options().returnNew(true),
            Event.class
        );

        if (reservedEvent == null) {
            throw new CapacityFullException(
                "Event registration is closed: maximum capacity reached"
            );
        }

        Registration registration = new Registration();
        registration.setId(
            sequenceGeneratorService.generateSequence("registrations")
        );
        registration.setEventId(eventId);
        registration.setUserId(user.getId());
        registration.setStatus(RegistrationStatus.CONFIRMED);

        try {
            registration = registrationRepository.save(registration);
        } catch (DuplicateKeyException ex) {
            releaseReservedSeat(eventId);
            throw new DuplicateRegistrationException(
                "You are already registered for this event"
            );
        } catch (RuntimeException ex) {
            releaseReservedSeat(eventId);
            throw ex;
        }

        return toResponse(registration);
    }

    private void releaseReservedSeat(Long eventId) {
        mongoTemplate.updateFirst(
            Query.query(where("_id").is(eventId)),
            new Update().inc("confirmedCount", -1),
            Event.class
        );
    }

    public List<RegistrationResponse> getMyRegistrations(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return registrationRepository
            .findByUserIdOrderByRegisteredAtDesc(user.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public List<RegistrationResponse> getAllRegistrations() {
        return registrationRepository.findAllByOrderByRegisteredAtDesc()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public List<RegistrationResponse> getRegistrationsByEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException(
                "Event not found with id: " + eventId
            );
        }

        return registrationRepository
            .findByEventIdOrderByRegisteredAtDesc(eventId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private RegistrationResponse toResponse(Registration registration) {
        Event event = eventRepository.findById(registration.getEventId())
            .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        User user = userRepository.findById(registration.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new RegistrationResponse(
            registration.getId(),
            event.getId(),
            event.getTitle(),
            user.getId(),
            user.getName(),
            user.getEmail(),
            registration.getStatus(),
            registration.getRegisteredAt()
        );
    }
}
