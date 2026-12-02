package com.eventhub.eventhub.model;

import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.model.enums.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Individual ticket issued for a single Attendee inside a Booking.
 *
 * // OOAD: Composition Child (Booking *-- Ticket)
 * // OOAD: Association (links Event and Attendee)
 * // OOAD: State Transition Enforcement (markAsUsed, voidTicket)
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_code", nullable = false, unique = true, length = 16)
    private String ticketCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendee_id", nullable = false)
    private Attendee attendee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    public Ticket() {
    }

    public Ticket(String ticketCode, Event event, Attendee attendee) {
        this.ticketCode = ticketCode;
        this.event = event;
        this.attendee = attendee;
        this.status = TicketStatus.VALID;
    }

    /**
     * // OOAD: State Transition Enforcement — VALID -> USED (Check-In).
     */
    public void markAsUsed() {
        if (this.status == TicketStatus.VOID) {
            throw new BusinessException("Ticket Cancelled");
        }
        if (this.status == TicketStatus.USED) {
            throw new BusinessException("Ticket is already checked in.");
        }
        this.status = TicketStatus.USED;
        this.checkedInAt = LocalDateTime.now();
    }

    /**
     * // OOAD: State Transition Enforcement — VALID -> VOID (Booking/Event Cancellation).
     */
    public void voidTicket() {
        if (this.status == TicketStatus.USED) {
            throw new BusinessException("Cannot void a ticket that has already been used for check-in.");
        }
        this.status = TicketStatus.VOID;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Attendee getAttendee() {
        return attendee;
    }

    public void setAttendee(Attendee attendee) {
        this.attendee = attendee;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }
}
