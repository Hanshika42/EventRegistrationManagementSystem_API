package com.example.eventregisteration.repository;

import com.example.eventregisteration.entity.Event;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EventRepository extends MongoRepository<Event, Long> {
}
