package com.eventhub.eventhub.controller;

import com.eventhub.eventhub.config.AuthInterceptor;
import com.eventhub.eventhub.dto.EventResponse;
import com.eventhub.eventhub.dto.RefundResponse;
import com.eventhub.eventhub.dto.TicketResponse;
import com.eventhub.eventhub.model.enums.EventCategory;
import com.eventhub.eventhub.service.EventService;
import com.eventhub.eventhub.service.RefundService;
import com.eventhub.eventhub.service.TicketService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Protected REST endpoints for the 3-tab Attendee Dashboard and digital ticket view.
 */
@RestController
@RequestMapping("/api/attendee")
public class AttendeeRestController {

    private final EventService eventService;
    private final TicketService ticketService;
    private final RefundService refundService;

    public AttendeeRestController(EventService eventService,
                                  TicketService ticketService,
                                  RefundService refundService) {
        this.eventService = eventService;
        this.ticketService = ticketService;
        this.refundService = refundService;
    }

    @GetMapping("/events/available")
    public ResponseEntity<List<EventResponse>> getAvailableEvents(
            @RequestParam(required = false) EventCategory category) {
        return ResponseEntity.ok(eventService.getAvailableEvents(category));
    }

    @GetMapping("/tickets/registered")
    public ResponseEntity<List<TicketResponse>> getRegisteredTickets(HttpSession session) {
        Long attendeeId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(ticketService.getAttendeeRegisteredTickets(attendeeId));
    }

    @GetMapping("/tickets/completed")
    public ResponseEntity<List<TicketResponse>> getCompletedTickets(HttpSession session) {
        Long attendeeId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(ticketService.getAttendeeCompletedTickets(attendeeId));
    }

    @GetMapping("/tickets/cancelled-by-organizer")
    public ResponseEntity<List<TicketResponse>> getCancelledByOrganizerTickets(HttpSession session) {
        Long attendeeId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(ticketService.getAttendeeCancelledByOrganizerTickets(attendeeId));
    }

    @GetMapping("/refunds")
    public ResponseEntity<List<RefundResponse>> getRefunds(HttpSession session) {
        Long attendeeId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(refundService.getAttendeeRefunds(attendeeId));
    }

    @GetMapping("/tickets/{ticketCode}")
    public ResponseEntity<TicketResponse> getTicketByCode(@PathVariable String ticketCode, HttpSession session) {
        Long attendeeId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(ticketService.getTicketByCodeForAttendee(attendeeId, ticketCode));
    }
}
