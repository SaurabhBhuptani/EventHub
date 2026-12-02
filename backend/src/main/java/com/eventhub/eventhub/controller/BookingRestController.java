package com.eventhub.eventhub.controller;

import com.eventhub.eventhub.config.AuthInterceptor;
import com.eventhub.eventhub.dto.BookingRequest;
import com.eventhub.eventhub.dto.BookingResponse;
import com.eventhub.eventhub.service.BookingService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Protected REST endpoints for Attendee group booking and cancellation.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingRestController {

    private final BookingService bookingService;

    public BookingRestController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request,
                                                         HttpSession session) {
        Long initiatorId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(initiatorId, request));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Long bookingId, HttpSession session) {
        Long initiatorId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ResponseEntity.ok(bookingService.cancelBooking(initiatorId, bookingId));
    }
}
