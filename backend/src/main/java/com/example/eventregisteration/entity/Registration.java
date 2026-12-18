package com.example.eventregisteration.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "registrations")
@CompoundIndex(
    name = "unique_event_user_registration",
    def = "{'eventId': 1, 'userId': 1}",
    unique = true
)
public class Registration {

    @Id
    private Long id;

    // References to documents in events and users collections.
    private Long eventId;
    private Long userId;

    private RegistrationStatus status = RegistrationStatus.CONFIRMED;
    private Instant registeredAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }
    public Instant getRegisteredAt() { return registeredAt; }
}
