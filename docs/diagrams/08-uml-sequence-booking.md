# UML Sequence Diagram — Group Booking via Attendee UIDs

This Sequence Diagram traces `POST /api/bookings` from `frontend/js/booking.js` through `AuthInterceptor`, `BookingRestController`, `BookingService`, `SimulatedPaymentGateway`, and JPA repositories.

```mermaid
sequenceDiagram
    autonumber
    actor Initiator as Attendee (Browser)
    participant JS as booking.js / api.js
    participant INT as AuthInterceptor
    participant CTRL as BookingRestController
    participant SVC as BookingService
    participant EVSVC as EventService
    participant ATTREPO as AttendeeRepository
    participant TKTREPO as TicketRepository
    participant PAY as SimulatedPaymentGateway
    participant BKREPO as BookingRepository

    Initiator->>JS: Submit seatCount, additionalUids, paymentMethod & details
    JS->>JS: Validate UPI / CARD (16 digits, MM/YY, CVV) if price > 0
    JS->>INT: POST /api/bookings (with JSESSIONID cookie)
    INT->>INT: Verify session & Role == ATTENDEE
    INT->>CTRL: Forward request
    CTRL->>SVC: createBooking(initiatorId, BookingRequest)
    SVC->>EVSVC: findEventOrThrow(eventId)
    SVC->>SVC: Verify OPEN, startDateTime > NOW(), additionalUids.size == seatCount - 1
    SVC->>ATTREPO: findById(initiatorId)
    loop For each additional UID
        SVC->>ATTREPO: findByUid(normalizedUid)
    end
    SVC->>SVC: Reject duplicate UIDs
    loop For each resolved Attendee
        SVC->>TKTREPO: existsByEventIdAndAttendeeIdAndStatusIn(eventId, attId, [VALID, USED])
    end
    SVC->>SVC: validatePaymentDetails(totalAmount, request)
    SVC->>EVSVC: event.reserveSeats(seatCount)
    loop For each Attendee
        SVC->>SVC: Create Ticket(EH-XXXXXX, VALID) & booking.addTicket(ticket)
    end
    SVC->>PAY: processPayment(booking, totalAmount, paymentMethod)
    PAY-->>SVC: Payment(TXN-XXXXXX, SUCCESS)
    SVC->>BKREPO: save(booking)
    BKREPO-->>SVC: Saved Booking (cascades Tickets & Payment)
    SVC-->>CTRL: BookingResponse
    CTRL-->>JS: 201 Created (JSON)
    JS-->>Initiator: Display BookingRef, TransactionID & Ticket Links
```
