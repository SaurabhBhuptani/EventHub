package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByEventIdAndStatus(Long eventId, BookingStatus status);

    boolean existsByBookingReference(String bookingReference);
}
