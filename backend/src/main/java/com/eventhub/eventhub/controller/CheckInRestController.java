package com.eventhub.eventhub.controller;

import com.eventhub.eventhub.config.AuthInterceptor;
import com.eventhub.eventhub.dto.CheckInRequest;
import com.eventhub.eventhub.dto.CheckInResponse;
import com.eventhub.eventhub.dto.RosterItemResponse;
import com.eventhub.eventhub.service.CheckInService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Protected REST endpoints for Organizer attendee roster and live ticket verification.
 */
@RestController
@RequestMapping("/api/organizer/events/{eventId}")
public class CheckInRestController {

    private final CheckInService checkInService;

    public CheckInRestController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @GetMapping("/roster")
    public ResponseEntity<List<RosterItemResponse>> getRoster(@PathVariable Long eventId, HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(checkInService.getEventRoster(organizerId, eventId));
    }

    @PostMapping("/checkin")
    public ResponseEntity<CheckInResponse> checkIn(@PathVariable Long eventId,
                                                   @Valid @RequestBody CheckInRequest request,
                                                   HttpSession session) {
        Long organizerId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(checkInService.checkInTicket(organizerId, eventId, request.getTicketCode()));
    }
}
