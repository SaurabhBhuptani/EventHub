package com.eventhub.eventhub.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for verifying and checking in a ticket at the event console.
 */
public class CheckInRequest {

    @NotBlank(message = "Ticket code is required.")
    private String ticketCode;

    public CheckInRequest() {
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }
}
