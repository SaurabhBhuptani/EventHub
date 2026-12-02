package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.TicketResponse;
import com.eventhub.eventhub.exception.ForbiddenException;
import com.eventhub.eventhub.exception.ResourceNotFoundException;
import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Event;
import com.eventhub.eventhub.model.Ticket;
import com.eventhub.eventhub.model.enums.BookingStatus;
import com.eventhub.eventhub.model.enums.EventStatus;
import com.eventhub.eventhub.model.enums.TicketStatus;
import com.eventhub.eventhub.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Queries and formats digital tickets for Attendee dashboards and ticket views.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getAttendeeRegisteredTickets(Long attendeeId) {
        LocalDateTime now = LocalDateTime.now();
        List<Ticket> tickets = ticketRepository.findByAttendeeIdAndStatusInOrderByEventStartDateTimeAsc(
                attendeeId,
                List.of(TicketStatus.VALID, TicketStatus.USED)
        );

        return tickets.stream()
                .filter(ticket -> ticket.getEvent().getStatus() != EventStatus.CANCELLED
                        && !isCompletedOrPastEvent(ticket.getEvent(), now))
                .map(ticket -> toTicketResponse(ticket, attendeeId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getAttendeeCompletedTickets(Long attendeeId) {
        LocalDateTime now = LocalDateTime.now();
        List<Ticket> tickets = ticketRepository.findByAttendeeIdOrderByEventStartDateTimeDesc(attendeeId);

        return tickets.stream()
                .filter(ticket -> ticket.getEvent().getStatus() != EventStatus.CANCELLED
                        && ticket.getBooking().getStatus() != BookingStatus.CANCELLED
                        && isCompletedOrPastEvent(ticket.getEvent(), now))
                .map(ticket -> toTicketResponse(ticket, attendeeId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getAttendeeCancelledByOrganizerTickets(Long attendeeId) {
        List<Ticket> tickets = ticketRepository.findByAttendeeIdOrderByEventStartDateTimeDesc(attendeeId);

        return tickets.stream()
                .filter(ticket -> ticket.getEvent().getStatus() == EventStatus.CANCELLED)
                .map(ticket -> toTicketResponse(ticket, attendeeId))
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByCodeForAttendee(Long attendeeId, String ticketCode) {
        Ticket ticket = ticketRepository.findByTicketCode(ticketCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketCode));

        boolean isOwner = ticket.getAttendee().getId().equals(attendeeId);
        boolean isInitiator = ticket.getBooking().getInitiator().getId().equals(attendeeId);
        if (!isOwner && !isInitiator) {
            throw new ForbiddenException("You do not have permission to view this ticket.");
        }

        return toTicketResponse(ticket, attendeeId);
    }

    public TicketResponse toTicketResponse(Ticket ticket, Long viewerAttendeeId) {
        Event event = ticket.getEvent();
        Booking booking = ticket.getBooking();

        TicketResponse dto = new TicketResponse();
        dto.setId(ticket.getId());
        dto.setTicketCode(ticket.getTicketCode());
        dto.setStatus(ticket.getStatus());
        dto.setCheckedInAt(ticket.getCheckedInAt());
        dto.setEventId(event.getId());
        dto.setEventTitle(event.getTitle());
        dto.setEventCategoryDisplayName(event.getCategory().getDisplayName());
        dto.setEventVenue(event.getVenue());
        dto.setEventStartDateTime(event.getStartDateTime());
        dto.setEventEndDateTime(event.getEndDateTime());
        dto.setEventStatus(event.getStatus());
        dto.setOrganizerName(event.getOrganizer().getName());
        dto.setOrganizationName(event.getOrganizer().getOrganizationName());
        dto.setOrganizerEmail(event.getOrganizer().getEmail());
        dto.setOrganizerPhone(event.getOrganizer().getContactPhone());
        dto.setCancellationRefundPercent(event.getCancellationRefundPercent());
        dto.setAttendeeName(ticket.getAttendee().getName());
        dto.setAttendeeUid(ticket.getAttendee().getUid());
        dto.setBookingId(booking.getId());
        dto.setBookingReference(booking.getBookingReference());
        dto.setBookingStatus(booking.getStatus());
        dto.setInitiatorId(booking.getInitiator().getId());
        dto.setInitiatorName(booking.getInitiator().getName());

        boolean anyTicketUsed = booking.getTickets().stream()
                .anyMatch(t -> t.getStatus() == TicketStatus.USED);
        boolean canCancel = viewerAttendeeId != null
                && booking.getInitiator().getId().equals(viewerAttendeeId)
                && booking.getStatus() == BookingStatus.CONFIRMED
                && LocalDateTime.now().isBefore(event.getStartDateTime())
                && !anyTicketUsed;
        dto.setCanCancel(canCancel);

        if (ticket.getStatus() == TicketStatus.USED) {
            dto.setAttendanceStatus("Attended");
        } else {
            dto.setAttendanceStatus("Unattended");
        }
        return dto;
    }

    private boolean isCompletedOrPastEvent(Event event, LocalDateTime now) {
        return event.getStatus() == EventStatus.COMPLETED || event.getEndDateTime().isBefore(now);
    }
}
