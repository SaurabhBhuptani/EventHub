# UML Sequence Diagram — Cancellation & Refund Processing

This document covers both cancellation flows implemented in EventHub:
1. **Attendee-Initiated Booking Cancellation** (`POST /api/bookings/{bookingId}/cancel`) — uses `event.cancellationRefundPercent`.
2. **Organizer-Initiated Event Cancellation** (`PATCH /api/organizer/events/{eventId}/status?status=CANCELLED`) — issues **100%** refunds.

## Flow A: Attendee Cancels Booking

```mermaid
sequenceDiagram
    autonumber
    actor Att as Attendee (Initiator)
    participant JS as attendee-dashboard.js
    participant CTRL as BookingRestController
    participant SVC as BookingService
    participant BKREPO as BookingRepository
    participant REFSVC as RefundService
    participant REFREPO as RefundRepository

    Att->>JS: Click Cancel Booking
    JS->>CTRL: POST /api/bookings/{bookingId}/cancel
    CTRL->>SVC: cancelBooking(initiatorId, bookingId)
    SVC->>BKREPO: findById(bookingId)
    SVC->>SVC: Verify booking.initiator.id == initiatorId
    SVC->>SVC: Verify NOW() < event.startDateTime
    SVC->>SVC: Verify no Ticket has status == USED
    SVC->>SVC: booking.cancel() (Booking -> CANCELLED, Tickets -> VOID)
    SVC->>SVC: event.releaseSeats(booking.seatCount)
    SVC->>BKREPO: save(booking)
    SVC->>REFSVC: issueRefund(saved, event.cancellationRefundPercent, BOOKING_CANCELLED_BY_ATTENDEE)
    REFSVC->>REFREPO: save(Refund)
    REFSVC-->>SVC: Refund
    SVC-->>CTRL: BookingResponse (with refundAmount & refundPercentage)
    CTRL-->>JS: 200 OK (JSON)
    JS-->>Att: Show refund alert & refresh tabs (event is re-bookable)
```

## Flow B: Organizer Cancels Event

```mermaid
sequenceDiagram
    autonumber
    actor Org as Organizer
    participant JS as organizer-dashboard.js
    participant CTRL as OrganizerEventRestController
    participant EVSVC as EventService
    participant BKREPO as BookingRepository
    participant REFSVC as RefundService
    participant EVREPO as EventRepository

    Org->>JS: Click Cancel Event
    JS->>CTRL: PATCH /api/organizer/events/{eventId}/status?status=CANCELLED
    CTRL->>EVSVC: updateEventStatus(organizerId, eventId, CANCELLED)
    EVSVC->>EVSVC: findOwnedEventOrThrow(organizerId, eventId)
    EVSVC->>EVSVC: event.cancel()
    EVSVC->>BKREPO: findByEventIdAndStatus(eventId, CONFIRMED)
    loop For each CONFIRMED Booking
        EVSVC->>EVSVC: booking.cancelByEventCancellation() (Booking -> CANCELLED, VALID Tickets -> VOID)
    end
    EVSVC->>BKREPO: saveAll(confirmedBookings)
    loop For each cancelled Booking
        EVSVC->>REFSVC: issueRefund(booking, 100, EVENT_CANCELLED_BY_ORGANIZER)
    end
    EVSVC->>EVREPO: save(event)
    EVSVC-->>CTRL: EventResponse
    CTRL-->>JS: 200 OK (JSON)
```
