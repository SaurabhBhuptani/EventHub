package com.eventhub.eventhub.dto;

import com.eventhub.eventhub.model.enums.TicketStatus;

import java.time.LocalDateTime;

/**
 * Response DTO for a single row in the Organizer Attendee Roster table.
 */
public class RosterItemResponse {

    private String ticketCode;
    private String attendeeName;
    private String attendeeUid;
    private String bookedBy;
    private TicketStatus ticketStatus;
    private LocalDateTime checkedInAt;

    public RosterItemResponse() {
    }

    public RosterItemResponse(String ticketCode,
                              String attendeeName,
                              String attendeeUid,
                              String bookedBy,
                              TicketStatus ticketStatus,
                              LocalDateTime checkedInAt) {
        this.ticketCode = ticketCode;
        this.attendeeName = attendeeName;
        this.attendeeUid = attendeeUid;
        this.bookedBy = bookedBy;
        this.ticketStatus = ticketStatus;
        this.checkedInAt = checkedInAt;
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

    public String getBookedBy() {
        return bookedBy;
    }

    public void setBookedBy(String bookedBy) {
        this.bookedBy = bookedBy;
    }

    public TicketStatus getTicketStatus() {
        return ticketStatus;
    }

    public void setTicketStatus(TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public void setCheckedInAt(LocalDateTime checkedInAt) {
        this.checkedInAt = checkedInAt;
    }
}
