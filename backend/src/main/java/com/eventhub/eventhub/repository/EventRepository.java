package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Event;
import com.eventhub.eventhub.model.enums.EventCategory;
import com.eventhub.eventhub.model.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByOrganizerIdOrderByStartDateTimeDesc(Long organizerId);

    List<Event> findByStatusAndStartDateTimeAfterAndAvailableSeatsGreaterThanOrderByStartDateTimeAsc(
            EventStatus status,
            LocalDateTime now,
            int minSeats
    );

    List<Event> findByStatusAndCategoryAndStartDateTimeAfterAndAvailableSeatsGreaterThanOrderByStartDateTimeAsc(
            EventStatus status,
            EventCategory category,
            LocalDateTime now,
            int minSeats
    );
}
