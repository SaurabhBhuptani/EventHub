package com.eventhub.eventhub.controller;

import com.eventhub.eventhub.config.AuthInterceptor;
import com.eventhub.eventhub.dto.EventRequest;
import com.eventhub.eventhub.dto.EventResponse;
import com.eventhub.eventhub.model.enums.EventStatus;
import com.eventhub.eventhub.service.EventService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Protected REST endpoints for Organizer event management.
 */
@RestController
@RequestMapping("/api/organizer/events")
public class OrganizerEventRestController {

    private final EventService eventService;

    public OrganizerEventRestController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getMyEvents(HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(eventService.getOrganizerEvents(organizerId));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getMyEvent(@PathVariable Long eventId, HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(eventService.getOrganizerEventById(organizerId, eventId));
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request, HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(organizerId, request));
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable Long eventId,
                                                     @Valid @RequestBody EventRequest request,
                                                     HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(eventService.updateEvent(organizerId, eventId, request));
    }

    @PatchMapping("/{eventId}/status")
    public ResponseEntity<EventResponse> updateStatus(@PathVariable Long eventId,
                                                      @RequestParam EventStatus status,
                                                      HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(eventService.updateEventStatus(organizerId, eventId, status));
    }
}
