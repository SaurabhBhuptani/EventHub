package com.eventhub.eventhub.dto;

import java.time.LocalDateTime;

/**
 * Response DTO returned by the Organizer Check-In Console.
 */
public class CheckInResponse {

    private String outcome;
    private String alertType;
    private String message;
    private String ticketCode;
    private String attendeeName;
    private String attendeeUid;
    private LocalDateTime checkedInAt;

    public CheckInResponse() {
    }

    public CheckInResponse(String outcome,
                           String alertType,
                           String message,
                           String ticketCode,
                           String attendeeName,
                           String attendeeUid,
                           LocalDateTime checkedInAt) {
        this.outcome = outcome;
        this.alertType = alertType;
        this.message = message;
        this.ticketCode = ticketCode;
        this.attendeeName = attendeeName;
        this.attendeeUid = attendeeUid;
        this.checkedInAt = checkedInAt;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public String getAttendeeName() {
        return attendeeName;
    }

    public void setAttendeeName(String attendeeName) {
        this.attendeeName = attendeeName;
    }

    public String getAttendeeUid() {
        return attendeeUid;
    }

    public void setAttendeeUid(String attendeeUid) {
        this.attendeeUid = attendeeUid;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }
}
