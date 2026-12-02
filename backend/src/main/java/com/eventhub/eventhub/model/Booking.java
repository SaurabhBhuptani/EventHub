package com.eventhub.eventhub.model;

import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.model.enums.BookingStatus;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Group or individual booking initiated by an Attendee.
 *
 * // OOAD: Composition (Booking *-- Ticket)
 * // OOAD: State Transition Enforcement (CONFIRMED -> CANCELLED)
 */
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 20)
    private String bookingReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "initiator_id", nullable = false)
    private Attendee initiator;

    @Column(name = "seat_count", nullable = false)
    private int seatCount;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(name = "booked_at", nullable = false)
    private LocalDateTime bookedAt;

    // OOAD: Composition (Booking *-- Ticket)
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ticket> tickets = new ArrayList<>();

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Payment payment;

    public Booking() {
    }

    public Booking(String bookingReference, Event event, Attendee initiator, int seatCount, double totalAmount) {
        this.bookingReference = bookingReference;
        this.event = event;
        this.initiator = initiator;
        this.seatCount = seatCount;
        this.totalAmount = totalAmount;
        this.status = BookingStatus.CONFIRMED;
        this.bookedAt = LocalDateTime.now();
    }

    /**
     * // OOAD: Composition helper maintaining bidirectional consistency.
     */
    public void addTicket(Ticket ticket) {
        ticket.setBooking(this);
        this.tickets.add(ticket);
    }

    /**
     * // OOAD: State Transition Enforcement — CONFIRMED -> CANCELLED (voids all child tickets).
     */
    public void cancel() {
        if (this.status != BookingStatus.CONFIRMED) {
            throw new BusinessException("Booking is already cancelled.");
        }
        this.status = BookingStatus.CANCELLED;
        for (Ticket ticket : this.tickets) {
            ticket.voidTicket();
        }
    }

    /**
     * // OOAD: State Transition Enforcement — cascades Organizer event cancellation to CONFIRMED bookings.
     */
    public void cancelByEventCancellation() {
        if (this.status != BookingStatus.CONFIRMED) {
            return;
        }
        this.status = BookingStatus.CANCELLED;
        for (Ticket ticket : this.tickets) {
            if (ticket.getStatus() == com.eventhub.eventhub.model.enums.TicketStatus.VALID) {
                ticket.voidTicket();
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Attendee getInitiator() {
        return initiator;
    }

    public void setInitiator(Attendee initiator) {
        this.initiator = initiator;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public void setBookedAt(LocalDateTime bookedAt) {
        this.bookedAt = bookedAt;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}
