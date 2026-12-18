package com.example.eventregisteration.repository;

import com.example.eventregisteration.entity.Registration;
import com.example.eventregisteration.entity.RegistrationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface RegistrationRepository extends MongoRepository<Registration, Long> {

    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);
    long countByEventId(Long eventId);
    boolean existsByEventIdAndUserId(Long eventId, Long userId);

    List<Registration> findByUserIdOrderByRegisteredAtDesc(Long userId);
    List<Registration> findByEventIdOrderByRegisteredAtDesc(Long eventId);
    List<Registration> findAllByOrderByRegisteredAtDesc();
}
