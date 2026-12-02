package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.CheckInResponse;
import com.eventhub.eventhub.dto.RosterItemResponse;
import com.eventhub.eventhub.model.Ticket;
import com.eventhub.eventhub.model.enums.TicketStatus;
import com.eventhub.eventhub.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Handles Organizer attendee roster queries and live ticket verification / check-in.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 */
@Service
public class CheckInService {

    private static final DateTimeFormatter CHECKIN_TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final TicketRepository ticketRepository;
    private final EventService eventService;

    public CheckInService(TicketRepository ticketRepository, EventService eventService) {
        this.ticketRepository = ticketRepository;
        this.eventService = eventService;
    }

    @Transactional(readOnly = true)
    public List<RosterItemResponse> getEventRoster(Long organizerId, Long eventId) {
        eventService.findOwnedEventOrThrow(organizerId, eventId);
        return ticketRepository.findByEventIdOrderByIdAsc(eventId).stream()
                .map(ticket -> new RosterItemResponse(
                        ticket.getTicketCode(),
                        ticket.getAttendee().getName(),
                        ticket.getAttendee().getUid(),
                        ticket.getBooking().getInitiator().getName() + " (" + ticket.getBooking().getInitiator().getUid() + ")",
                        ticket.getStatus(),
                        ticket.getCheckedInAt()
                ))
                .toList();
    }

    @Transactional
    public CheckInResponse checkInTicket(Long organizerId, Long eventId, String rawTicketCode) {
        eventService.findOwnedEventOrThrow(organizerId, eventId);

        String normalizedCode = rawTicketCode == null ? "" : rawTicketCode.trim().toUpperCase();
        Optional<Ticket> ticketOpt = ticketRepository.findByTicketCode(normalizedCode);

        if (ticketOpt.isEmpty() || !ticketOpt.get().getEvent().getId().equals(eventId)) {
            return new CheckInResponse(
                    "INVALID",
                    "danger",
                    "Invalid Ticket Code",
                    normalizedCode,
                    null,
                    null,
                    null
            );
        }

        Ticket ticket = ticketOpt.get();
        String attendeeName = ticket.getAttendee().getName();
        String attendeeUid = ticket.getAttendee().getUid();

        if (ticket.getStatus() == TicketStatus.VOID) {
            return new CheckInResponse(
                    "VOID",
                    "danger",
                    "Ticket Cancelled",
                    ticket.getTicketCode(),
                    attendeeName,
                    attendeeUid,
                    null
            );
        }

        if (ticket.getStatus() == TicketStatus.USED) {
            String ts = ticket.getCheckedInAt() != null
                    ? ticket.getCheckedInAt().format(CHECKIN_TIME_FMT)
                    : "earlier";
            return new CheckInResponse(
                    "ALREADY_USED",
                    "warning",
                    "Already Checked In at " + ts,
                    ticket.getTicketCode(),
                    attendeeName,
                    attendeeUid,
                    ticket.getCheckedInAt()
            );
        }

        // OOAD: State Transition Enforcement — VALID -> USED
        ticket.markAsUsed();
        ticketRepository.save(ticket);

        return new CheckInResponse(
                "APPROVED",
                "success",
                "Check-In Approved",
                ticket.getTicketCode(),
                attendeeName,
                attendeeUid,
                ticket.getCheckedInAt()
        );
    }
}
