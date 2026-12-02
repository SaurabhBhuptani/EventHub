package com.eventhub.eventhub.model;

import com.eventhub.eventhub.model.enums.RefundReason;
import com.eventhub.eventhub.model.enums.RefundStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Refund record issued when an Organizer cancels an event (100%)
 * or an Attendee cancels a booking (event's cancellationRefundPercent).
 */
@Entity
@Table(name = "refunds")
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendee_id", nullable = false)
    private Attendee attendee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "original_amount", nullable = false)
    private double originalAmount;

    @Column(name = "refund_percentage", nullable = false)
    private int refundPercentage;

    @Column(name = "refund_amount", nullable = false)
    private double refundAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private RefundReason reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RefundStatus status;

    @Column(name = "refunded_at", nullable = false)
    private LocalDateTime refundedAt;

    public Refund() {
    }

    public Refund(Booking booking,
                  Attendee attendee,
                  Event event,
                  double originalAmount,
                  int refundPercentage,
                  double refundAmount,
                  RefundReason reason) {
        this.booking = booking;
        this.attendee = attendee;
        this.event = event;
        this.originalAmount = originalAmount;
        this.refundPercentage = refundPercentage;
        this.refundAmount = refundAmount;
        this.reason = reason;
        this.status = RefundStatus.PROCESSED;
        this.refundedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public Attendee getAttendee() {
        return attendee;
    }

    public Event getEvent() {
        return event;
    }

    public double getOriginalAmount() {
        return originalAmount;
    }

    public int getRefundPercentage() {
        return refundPercentage;
    }

    public double getRefundAmount() {
        return refundAmount;
    }

    public RefundReason getReason() {
        return reason;
    }

    public RefundStatus getStatus() {
        return status;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }
}
