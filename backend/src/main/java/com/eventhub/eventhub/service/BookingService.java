package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.BookingRequest;
import com.eventhub.eventhub.dto.BookingResponse;
import com.eventhub.eventhub.dto.TicketResponse;
import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.exception.ForbiddenException;
import com.eventhub.eventhub.exception.ResourceNotFoundException;
import com.eventhub.eventhub.model.Attendee;
import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Event;
import com.eventhub.eventhub.model.Payment;
import com.eventhub.eventhub.model.Refund;
import com.eventhub.eventhub.model.Ticket;
import com.eventhub.eventhub.model.enums.EventStatus;
import com.eventhub.eventhub.model.enums.PaymentMethod;
import com.eventhub.eventhub.model.enums.RefundReason;
import com.eventhub.eventhub.model.enums.TicketStatus;
import com.eventhub.eventhub.repository.AttendeeRepository;
import com.eventhub.eventhub.repository.BookingRepository;
import com.eventhub.eventhub.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Orchestrates group booking via Attendee UIDs, seat reservation, payment, and cancellation.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 * // OOAD: Polymorphism & Realization (depends on PaymentService interface)
 */
@Service
public class BookingService {

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BookingRepository bookingRepository;
    private final AttendeeRepository attendeeRepository;
    private final TicketRepository ticketRepository;
    private final EventService eventService;
    private final TicketService ticketService;
    private final PaymentService paymentService;
    private final RefundService refundService;

    public BookingService(BookingRepository bookingRepository,
                          AttendeeRepository attendeeRepository,
                          TicketRepository ticketRepository,
                          EventService eventService,
                          TicketService ticketService,
                          PaymentService paymentService,
                          RefundService refundService) {
        this.bookingRepository = bookingRepository;
        this.attendeeRepository = attendeeRepository;
        this.ticketRepository = ticketRepository;
        this.eventService = eventService;
        this.ticketService = ticketService;
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    @Transactional
    public BookingResponse createBooking(Long initiatorId, BookingRequest request) {
        Event event = eventService.findEventOrThrow(request.getEventId());
        if (event.getStatus() != EventStatus.OPEN) {
            throw new BusinessException("This event is not open for booking.");
        }
        if (!event.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Booking is closed because the event has already started.");
        }

        int seatCount = request.getSeatCount();
        List<String> additionalUids = request.getAdditionalUids() != null ? request.getAdditionalUids() : List.of();
        if (additionalUids.size() != seatCount - 1) {
            throw new BusinessException("Please provide exactly " + (seatCount - 1) + " additional Attendee UID(s).");
        }

        Attendee initiator = attendeeRepository.findById(initiatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendee account not found."));

        List<Attendee> attendees = resolveAndValidateAttendees(event, initiator, additionalUids);

        double totalAmount = event.getTicketPrice() * seatCount;
        validatePaymentDetails(totalAmount, request);

        // OOAD: Encapsulation — mutate availableSeats strictly via reserveSeats()
        event.reserveSeats(seatCount);

        Booking booking = new Booking(
                generateUniqueBookingReference(),
                event,
                initiator,
                seatCount,
                totalAmount
        );

        for (Attendee attendee : attendees) {
            Ticket ticket = new Ticket(generateUniqueTicketCode(), event, attendee);
            booking.addTicket(ticket);
        }

        // OOAD: Polymorphism — delegates to PaymentService interface
        Payment payment = paymentService.processPayment(booking, totalAmount, request.getPaymentMethod());
        booking.setPayment(payment);

        Booking saved = bookingRepository.save(booking);
        return toBookingResponse(saved, initiatorId);
    }

    @Transactional
    public BookingResponse cancelBooking(Long initiatorId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        if (!booking.getInitiator().getId().equals(initiatorId)) {
            throw new ForbiddenException("Only the booking initiator can cancel this booking.");
        }

        Event event = booking.getEvent();
        if (!LocalDateTime.now().isBefore(event.getStartDateTime())) {
            throw new BusinessException("Bookings cannot be cancelled after the event has started.");
        }

        boolean anyUsed = booking.getTickets().stream().anyMatch(t -> t.getStatus() == TicketStatus.USED);
        if (anyUsed) {
            throw new BusinessException("Cannot cancel booking because one or more tickets have already been checked in.");
        }

        // OOAD: State Transition Enforcement & Encapsulation
        booking.cancel();
        event.releaseSeats(booking.getSeatCount());

        Booking saved = bookingRepository.save(booking);
        Refund refund = refundService.issueRefund(
                saved,
                event.getCancellationRefundPercent(),
                RefundReason.BOOKING_CANCELLED_BY_ATTENDEE
        );

        BookingResponse response = toBookingResponse(saved, initiatorId);
        response.setRefundAmount(refund.getRefundAmount());
        response.setRefundPercentage(refund.getRefundPercentage());
        return response;
    }

    private void validatePaymentDetails(double totalAmount, BookingRequest request) {
        if (totalAmount <= 0.0) {
            return;
        }
        PaymentMethod method = request.getPaymentMethod();
        if (method == null || method == PaymentMethod.FREE) {
            throw new BusinessException("Please select CARD or UPI for priced events.");
        }
        String ref = request.getPaymentReference() == null ? "" : request.getPaymentReference().trim();
        if (method == PaymentMethod.UPI) {
            if (!ref.matches("^[a-zA-Z0-9.\\-_]{2,}@[a-zA-Z0-9]{2,}$")) {
                throw new BusinessException("Please enter a valid UPI ID (e.g., name@okaxis).");
            }
        } else if (method == PaymentMethod.CARD) {
            String digits = ref.replaceAll("[\\s-]+", "");
            if (!digits.matches("^\\d{16}$")) {
                throw new BusinessException("Please enter a valid 16-digit card number.");
            }
            String expiry = request.getCardExpiry() == null ? "" : request.getCardExpiry().trim();
            if (!expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
                throw new BusinessException("Please enter a valid card expiry (MM/YY).");
            }
            String cvv = request.getCardCvv() == null ? "" : request.getCardCvv().trim();
            if (!cvv.matches("^\\d{3,4}$")) {
                throw new BusinessException("Please enter a valid 3 or 4-digit CVV.");
            }
        }
    }

    private List<Attendee> resolveAndValidateAttendees(Event event, Attendee initiator, List<String> additionalUids) {
        List<Attendee> resolved = new ArrayList<>();
        Set<String> seenUids = new HashSet<>();

        resolved.add(initiator);
        seenUids.add(initiator.getUid());

        for (String rawUid : additionalUids) {
            String normalizedUid = rawUid == null ? "" : rawUid.trim().toUpperCase();
            if (normalizedUid.isEmpty()) {
                throw new BusinessException("All additional Attendee UID fields must be filled.");
            }
            if (!seenUids.add(normalizedUid)) {
                throw new BusinessException("Duplicate Attendee UID detected: " + normalizedUid);
            }
            Attendee additional = attendeeRepository.findByUid(normalizedUid)
                    .orElseThrow(() -> new BusinessException("No Attendee account found for UID: " + normalizedUid));
            resolved.add(additional);
        }

        for (Attendee attendee : resolved) {
            boolean alreadyRegistered = ticketRepository.existsByEventIdAndAttendeeIdAndStatusIn(
                    event.getId(),
                    attendee.getId(),
                    List.of(TicketStatus.VALID, TicketStatus.USED)
            );
            if (alreadyRegistered) {
                throw new BusinessException(
                        attendee.getName() + " (" + attendee.getUid() + ") is already registered for this event."
                );
            }
        }

        return resolved;
    }

    private BookingResponse toBookingResponse(Booking booking, Long viewerId) {
        BookingResponse dto = new BookingResponse();
        dto.setId(booking.getId());
        dto.setBookingReference(booking.getBookingReference());
        dto.setEventId(booking.getEvent().getId());
        dto.setEventTitle(booking.getEvent().getTitle());
        dto.setSeatCount(booking.getSeatCount());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setStatus(booking.getStatus());
        dto.setBookedAt(booking.getBookedAt());

        if (booking.getPayment() != null) {
            dto.setTransactionId(booking.getPayment().getTransactionId());
            dto.setPaymentMethod(booking.getPayment().getMethod());
            dto.setPaymentStatus(booking.getPayment().getStatus());
        }

        List<TicketResponse> ticketDtos = booking.getTickets().stream()
                .map(t -> ticketService.toTicketResponse(t, viewerId))
                .toList();
        dto.setTickets(ticketDtos);
        return dto;
    }

    private String generateUniqueBookingReference() {
        String candidate;
        do {
            candidate = "BK-" + randomCode(6);
        } while (bookingRepository.existsByBookingReference(candidate));
        return candidate;
    }

    private String generateUniqueTicketCode() {
        String candidate;
        do {
            candidate = "EH-" + randomCode(6);
        } while (ticketRepository.existsByTicketCode(candidate));
        return candidate;
    }

    private String randomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }
}
