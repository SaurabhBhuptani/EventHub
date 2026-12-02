package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.CategoryResponse;
import com.eventhub.eventhub.dto.EventRequest;
import com.eventhub.eventhub.dto.EventResponse;
import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.exception.ForbiddenException;
import com.eventhub.eventhub.exception.ResourceNotFoundException;
import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Event;
import com.eventhub.eventhub.model.Organizer;
import com.eventhub.eventhub.model.Ticket;
import com.eventhub.eventhub.model.enums.BookingStatus;
import com.eventhub.eventhub.model.enums.EventCategory;
import com.eventhub.eventhub.model.enums.EventStatus;
import com.eventhub.eventhub.model.enums.RefundReason;
import com.eventhub.eventhub.model.enums.TicketStatus;
import com.eventhub.eventhub.repository.BookingRepository;
import com.eventhub.eventhub.repository.EventRepository;
import com.eventhub.eventhub.repository.OrganizerRepository;
import com.eventhub.eventhub.repository.PaymentRepository;
import com.eventhub.eventhub.repository.RefundRepository;
import com.eventhub.eventhub.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Manages academic event creation, updates, discovery, and lifecycle state transitions.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizerRepository organizerRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;
    private final RefundRepository refundRepository;
    private final RefundService refundService;

    public EventService(EventRepository eventRepository,
                        OrganizerRepository organizerRepository,
                        BookingRepository bookingRepository,
                        PaymentRepository paymentRepository,
                        TicketRepository ticketRepository,
                        RefundRepository refundRepository,
                        RefundService refundService) {
        this.eventRepository = eventRepository;
        this.organizerRepository = organizerRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.refundRepository = refundRepository;
        this.refundService = refundService;
    }

    public List<CategoryResponse> getCategories() {
        return Arrays.stream(EventCategory.values())
                .map(cat -> new CategoryResponse(cat.name(), cat.getDisplayName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getAvailableEvents(EventCategory category) {
        LocalDateTime now = LocalDateTime.now();
        List<Event> events = (category == null)
                ? eventRepository.findByStatusAndStartDateTimeAfterAndAvailableSeatsGreaterThanOrderByStartDateTimeAsc(
                        EventStatus.OPEN, now, 0)
                : eventRepository.findByStatusAndCategoryAndStartDateTimeAfterAndAvailableSeatsGreaterThanOrderByStartDateTimeAsc(
                        EventStatus.OPEN, category, now, 0);

        return events.stream().map(e -> toEventResponse(e, false)).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId) {
        Event event = findEventOrThrow(eventId);
        return toEventResponse(event, false);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getOrganizerEvents(Long organizerId) {
        return eventRepository.findByOrganizerIdOrderByStartDateTimeDesc(organizerId).stream()
                .map(e -> toEventResponse(e, true))
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getOrganizerEventById(Long organizerId, Long eventId) {
        Event event = findOwnedEventOrThrow(organizerId, eventId);
        return toEventResponse(event, true);
    }

    @Transactional
    public EventResponse createEvent(Long organizerId, EventRequest request) {
        validateEventDates(request.getStartDateTime(), request.getEndDateTime());

        Organizer organizer = organizerRepository.findById(organizerId)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer account not found."));

        Event event = new Event(
                organizer,
                request.getTitle().trim(),
                request.getCategory(),
                request.getDescription().trim(),
                request.getVenue().trim(),
                request.getStartDateTime(),
                request.getEndDateTime(),
                request.getTicketPrice(),
                request.getCancellationRefundPercent(),
                request.getTotalSeats()
        );

        Event saved = eventRepository.save(event);
        return toEventResponse(saved, true);
    }

    @Transactional
    public EventResponse updateEvent(Long organizerId, Long eventId, EventRequest request) {
        validateEventDates(request.getStartDateTime(), request.getEndDateTime());
        Event event = findOwnedEventOrThrow(organizerId, eventId);

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new BusinessException("Cannot edit a " + event.getStatus() + " event.");
        }

        event.setTitle(request.getTitle().trim());
        event.setCategory(request.getCategory());
        event.setDescription(request.getDescription().trim());
        event.setVenue(request.getVenue().trim());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setTicketPrice(request.getTicketPrice());
        event.setCancellationRefundPercent(request.getCancellationRefundPercent());
        event.updateTotalSeats(request.getTotalSeats());

        Event saved = eventRepository.save(event);
        return toEventResponse(saved, true);
    }

    @Transactional
    public EventResponse updateEventStatus(Long organizerId, Long eventId, EventStatus targetStatus) {
        Event event = findOwnedEventOrThrow(organizerId, eventId);

        switch (targetStatus) {
            case OPEN -> event.open();
            case CLOSED -> event.close();
            case COMPLETED -> {
                event.markCompleted();
                voidUnusedTicketsOnCompletion(event);
            }
            case CANCELLED -> {
                event.cancel();
                cascadeCancelBookings(event);
            }
        }

        Event saved = eventRepository.save(event);
        return toEventResponse(saved, true);
    }

    private void voidUnusedTicketsOnCompletion(Event event) {
        List<Ticket> unusedTickets = ticketRepository.findByEventIdAndStatus(event.getId(), TicketStatus.VALID);
        for (Ticket ticket : unusedTickets) {
            ticket.voidTicket();
        }
        ticketRepository.saveAll(unusedTickets);
    }

    private void cascadeCancelBookings(Event event) {
        List<Booking> confirmedBookings = bookingRepository.findByEventIdAndStatus(event.getId(), BookingStatus.CONFIRMED);
        for (Booking booking : confirmedBookings) {
            booking.cancelByEventCancellation();
        }
        bookingRepository.saveAll(confirmedBookings);
        for (Booking booking : confirmedBookings) {
            refundService.issueRefund(booking, 100, RefundReason.EVENT_CANCELLED_BY_ORGANIZER);
        }
    }

    public Event findOwnedEventOrThrow(Long organizerId, Long eventId) {
        Event event = findEventOrThrow(eventId);
        if (!event.getOrganizer().getId().equals(organizerId)) {
            throw new ForbiddenException("You do not have permission to manage this event.");
        }
        return event;
    }

    public Event findEventOrThrow(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));
    }

    private void validateEventDates(LocalDateTime start, LocalDateTime end) {
        if (!end.isAfter(start)) {
            throw new BusinessException("End date/time must be after start date/time.");
        }
    }

    public EventResponse toEventResponse(Event event, boolean includeRevenue) {
        EventResponse dto = new EventResponse();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setCategory(event.getCategory());
        dto.setCategoryDisplayName(event.getCategory().getDisplayName());
        dto.setDescription(event.getDescription());
        dto.setVenue(event.getVenue());
        dto.setStartDateTime(event.getStartDateTime());
        dto.setEndDateTime(event.getEndDateTime());
        dto.setTicketPrice(event.getTicketPrice());
        dto.setCancellationRefundPercent(event.getCancellationRefundPercent());
        dto.setTotalSeats(event.getTotalSeats());
        dto.setAvailableSeats(event.getAvailableSeats());
        dto.setBookedSeats(event.getBookedSeats());
        dto.setStatus(event.getStatus());
        dto.setOrganizerId(event.getOrganizer().getId());
        dto.setOrganizerName(event.getOrganizer().getName());
        dto.setOrganizationName(event.getOrganizer().getOrganizationName());
        dto.setOrganizerEmail(event.getOrganizer().getEmail());
        dto.setOrganizerPhone(event.getOrganizer().getContactPhone());
        if (includeRevenue) {
            double gross = paymentRepository.sumCollectedRevenueByEventId(event.getId());
            double refunds = refundRepository.sumRefundsByEventId(event.getId());
            dto.setCollectedRevenue(Math.max(0.0, gross - refunds));
        }
        return dto;
    }
}
