package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RefundRepository extends JpaRepository<Refund, Long> {

    List<Refund> findByAttendeeIdOrderByRefundedAtDesc(Long attendeeId);

    Optional<Refund> findByBookingId(Long bookingId);

    @Query("SELECT COALESCE(SUM(r.refundAmount), 0) FROM Refund r WHERE r.event.id = :eventId")
    double sumRefundsByEventId(@Param("eventId") Long eventId);
}
