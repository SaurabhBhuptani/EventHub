package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttendeeRepository extends JpaRepository<Attendee, Long> {

    Optional<Attendee> findByUid(String uid);

    boolean existsByUid(String uid);
}
