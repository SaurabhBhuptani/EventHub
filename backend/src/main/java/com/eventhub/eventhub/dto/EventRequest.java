package com.eventhub.eventhub.dto;

import com.eventhub.eventhub.model.enums.EventCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request payload for creating or updating an academic event.
 */
public class EventRequest {

    @NotBlank(message = "Event title is required.")
    @Size(max = 180, message = "Title must not exceed 180 characters.")
    private String title;

    @NotNull(message = "Event category is required.")
    private EventCategory category;

    @NotBlank(message = "Event description is required.")
    private String description;

    @NotBlank(message = "Venue is required.")
    @Size(max = 200, message = "Venue must not exceed 200 characters.")
    private String venue;

    @NotNull(message = "Start date and time is required.")
    private LocalDateTime startDateTime;

    @NotNull(message = "End date and time is required.")
    private LocalDateTime endDateTime;

    @Min(value = 0, message = "Ticket price cannot be negative.")
    private double ticketPrice;

    @Min(value = 0, message = "Cancellation refund percentage must be between 0 and 100.")
    @Max(value = 100, message = "Cancellation refund percentage must be between 0 and 100.")
    private int cancellationRefundPercent = 50;

    @Min(value = 1, message = "Total seats must be at least 1.")
    private int totalSeats;

    public EventRequest() {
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
        this.cancellationRefundPercent = cancellationRefundPercent;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }
}
