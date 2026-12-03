# Data Flow Diagram — Level 2 (Booking, Payment & Refund Processing)

This Level 2 DFD expands **Process 3.0 (Group Booking & Simulated Payment)** and **Process 4.0 (Cancellation & Refund Processing)** to match `BookingService`, `SimulatedPaymentGateway`, `EventService.cascadeCancelBookings`, and `RefundService`.

```mermaid
flowchart TD
    ATT["Attendee (Initiator)"]
    ORG["Organizer"]

    P31(("3.1 Validate Event & Seat Availability"))
    P32(("3.2 Resolve & Validate Group UIDs"))
    P33(("3.3 Validate Payment Details & Process"))
    P34(("3.4 Reserve Seats & Generate Tickets"))

    P41(("4.1 Validate Booking Cancellation Guards"))
    P42(("4.2 Void Tickets & Release Seats"))
    P43(("4.3 Cascade Organizer Event Cancellation"))
    P44(("4.4 Calculate & Issue Refund"))

    D1[("D1: attendees")]
    D2[("D2: events")]
    D3[("D3: bookings")]
    D4[("D4: tickets")]
    D5[("D5: payments")]
    D6[("D6: refunds")]

    ATT -->|"BookingRequest"| P31
    P31 -->|"Check OPEN, future start, seats"| D2
    P31 -->|"Validated Event"| P32
    P32 -->|"Lookup UIDs & No Duplicates"| D1
    P32 -->|"Check Not Already Registered (VALID/USED)"| D4
    P32 -->|"Resolved Attendee List"| P33
    P33 -->|"Validate UPI/CARD (if amount > 0) & Generate TXN-XXXXXX"| D5
    P33 -->|"Payment SUCCESS"| P34
    P34 -->|"Event.reserveSeats(N)"| D2
    P34 -->|"Save Booking (CONFIRMED)"| D3
    P34 -->|"Save 1 Ticket per UID (EH-XXXXXX)"| D4
    P34 -->|"BookingResponse"| ATT

    ATT -->|"POST /api/bookings/{id}/cancel"| P41
    P41 -->|"Verify Initiator, Before Start, No USED Tickets"| D3
    P41 -->|"Authorized"| P42
    P42 -->|"Booking.cancel() -> VOID Tickets"| D4
    P42 -->|"Event.releaseSeats(N)"| D2
    P42 -->|"Event cancellationRefundPercent"| P44

    ORG -->|"PATCH /api/organizer/events/{id}/status?status=CANCELLED"| P43
    P43 -->|"Find CONFIRMED Bookings & Void VALID Tickets"| D3
    P43 -->|"Void Tickets"| D4
    P43 -->|"100% Refund Reason: EVENT_CANCELLED_BY_ORGANIZER"| P44

    P44 -->|"Save Refund (PROCESSED)"| D6
    P44 -->|"RefundResponse"| ATT
```
