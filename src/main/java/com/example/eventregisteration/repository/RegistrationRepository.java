package com.example.eventregisteration.repository;

import com.example.eventregisteration.entity.Registration;
import com.example.eventregisteration.entity.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);
    boolean existsByEventIdAndUserIdAndStatus(Long eventId, Long userId, RegistrationStatus status);
    List<Registration> findByUserIdOrderByRegisteredAtDesc(Long userId);
    List<Registration> findByEventIdOrderByRegisteredAtDesc(Long eventId);
    List<Registration> findAllByOrderByRegisteredAtDesc();
}
