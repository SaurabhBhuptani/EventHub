package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Ticket;
import com.eventhub.eventhub.model.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketCode(String ticketCode);

    boolean existsByTicketCode(String ticketCode);

    List<Ticket> findByEventIdOrderByIdAsc(Long eventId);

    List<Ticket> findByEventIdAndStatus(Long eventId, TicketStatus status);

    boolean existsByEventIdAndAttendeeIdAndStatusIn(Long eventId, Long attendeeId, List<TicketStatus> statuses);

    List<Ticket> findByAttendeeIdAndStatusInOrderByEventStartDateTimeAsc(Long attendeeId, List<TicketStatus> statuses);

    List<Ticket> findByAttendeeIdOrderByEventStartDateTimeDesc(Long attendeeId);
}
