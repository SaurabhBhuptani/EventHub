package com.eventhub.eventhub.model;

import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.model.enums.EventCategory;
import com.eventhub.eventhub.model.enums.EventStatus;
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
 * Academic event created and managed by an Organizer.
 *
 * // OOAD: Association (Organizer 1 -- * Event)
 * // OOAD: Encapsulation (availableSeats mutated strictly via reserveSeats / releaseSeats)
 * // OOAD: State Transition Enforcement (open, close, markCompleted, cancel)
 */
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizer_id", nullable = false)
    private Organizer organizer;

    @Column(nullable = false, length = 180)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventCategory category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 200)
    private String venue;

    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;

    @Column(name = "ticket_price", nullable = false)
    private double ticketPrice;

    @Column(name = "cancellation_refund_percent", nullable = false)
    private int cancellationRefundPercent;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    // OOAD: Encapsulation — no public setter for availableSeats
    @Column(name = "available_seats", nullable = false)
    private int availableSeats;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Event() {
    }

    public Event(Organizer organizer,
                 String title,
                 EventCategory category,
                 String description,
                 String venue,
                 LocalDateTime startDateTime,
                 LocalDateTime endDateTime,
                 double ticketPrice,
                 int cancellationRefundPercent,
                 int totalSeats) {
        if (totalSeats < 1) {
            throw new BusinessException("Total seats must be at least 1.");
        }
        if (ticketPrice < 0) {
            throw new BusinessException("Ticket price cannot be negative.");
        }
        if (cancellationRefundPercent < 0 || cancellationRefundPercent > 100) {
            throw new BusinessException("Cancellation refund percentage must be between 0 and 100.");
        }
        this.organizer = organizer;
        this.title = title;
        this.category = category;
        this.description = description;
        this.venue = venue;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.ticketPrice = ticketPrice;
        this.cancellationRefundPercent = cancellationRefundPercent;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.status = EventStatus.OPEN;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * // OOAD: Encapsulation — safely reserves seats with status and capacity guards.
     */
    public void reserveSeats(int count) {
        if (this.status != EventStatus.OPEN) {
            throw new BusinessException("Event is not open for booking.");
        }
        if (count < 1) {
            throw new BusinessException("Seat count must be at least 1.");
        }
        if (this.availableSeats < count) {
            throw new BusinessException("Only " + this.availableSeats + " seats remaining.");
        }
        this.availableSeats -= count;
    }

    /**
     * // OOAD: Encapsulation — safely releases seats back into inventory on cancellation.
     */
    public void releaseSeats(int count) {
        if (count < 1) {
            throw new BusinessException("Release count must be at least 1.");
        }
        if (this.availableSeats + count > this.totalSeats) {
            throw new BusinessException("Cannot release more seats than total capacity.");
        }
        this.availableSeats += count;
    }

    /**
     * // OOAD: Encapsulation — adjusts totalSeats while preserving already-booked seats.
     */
    public void updateTotalSeats(int newTotalSeats) {
        int bookedSeats = getBookedSeats();
        if (newTotalSeats < bookedSeats) {
            throw new BusinessException(
                    "New total seats (" + newTotalSeats + ") cannot be less than already booked seats (" + bookedSeats + ")."
            );
        }
        this.totalSeats = newTotalSeats;
        this.availableSeats = newTotalSeats - bookedSeats;
    }

    public int getBookedSeats() {
        return this.totalSeats - this.availableSeats;
    }

    /**
     * // OOAD: State Transition Enforcement — CLOSED -> OPEN
     */
    public void open() {
        if (this.status == EventStatus.COMPLETED || this.status == EventStatus.CANCELLED) {
            throw new BusinessException("Cannot reopen a " + this.status + " event.");
        }
        this.status = EventStatus.OPEN;
    }

    /**
     * // OOAD: State Transition Enforcement — OPEN -> CLOSED
     */
    public void close() {
        if (this.status == EventStatus.COMPLETED || this.status == EventStatus.CANCELLED) {
            throw new BusinessException("Cannot close a " + this.status + " event.");
        }
        this.status = EventStatus.CLOSED;
    }

    /**
     * // OOAD: State Transition Enforcement — OPEN/CLOSED -> COMPLETED
     */
    public void markCompleted() {
        if (this.status == EventStatus.CANCELLED) {
            throw new BusinessException("Cancelled events cannot be marked as completed.");
        }
        if (this.status == EventStatus.COMPLETED) {
            throw new BusinessException("Event is already completed.");
        }
        this.status = EventStatus.COMPLETED;
    }

    /**
     * // OOAD: State Transition Enforcement — OPEN/CLOSED -> CANCELLED
     */
    public void cancel() {
        if (this.status == EventStatus.COMPLETED) {
            throw new BusinessException("Completed events cannot be cancelled.");
        }
        if (this.status == EventStatus.CANCELLED) {
            throw new BusinessException("Event is already cancelled.");
        }
        this.status = EventStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Organizer getOrganizer() {
        return organizer;
    }

    public void setOrganizer(Organizer organizer) {
        this.organizer = organizer;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public EventCategory getCategory() {
        return category;
    }

    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public int getCancellationRefundPercent() {
        return cancellationRefundPercent;
    }

    public void setCancellationRefundPercent(int cancellationRefundPercent) {
        if (cancellationRefundPercent < 0 || cancellationRefundPercent > 100) {
            throw new BusinessException("Cancellation refund percentage must be between 0 and 100.");
        }
        this.cancellationRefundPercent = cancellationRefundPercent;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public EventStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
