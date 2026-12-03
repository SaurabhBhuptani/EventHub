# UML Sequence Diagram — Organizer Ticket Check-In Console

This Sequence Diagram traces `POST /api/organizer/events/{eventId}/checkin` in `CheckInRestController` and `CheckInService`, covering all 4 outcomes (`INVALID`, `VOID`, `ALREADY_USED`, `APPROVED`).

```mermaid
sequenceDiagram
    autonumber
    actor Org as Organizer
    participant JS as checkin.js
    participant INT as AuthInterceptor
    participant CTRL as CheckInRestController
    participant SVC as CheckInService
    participant EVSVC as EventService
    participant TKTREPO as TicketRepository

    Org->>JS: Enter ticketCode & submit
    JS->>INT: POST /api/organizer/events/{eventId}/checkin
    INT->>INT: Verify session & Role == ORGANIZER
    INT->>CTRL: Forward request
    CTRL->>SVC: checkInTicket(organizerId, eventId, ticketCode)
    SVC->>EVSVC: findOwnedEventOrThrow(organizerId, eventId)
    SVC->>TKTREPO: findByTicketCode(normalizedCode)

    alt Ticket not found OR ticket.event.id != eventId
        SVC-->>CTRL: CheckInResponse(INVALID, danger, "Invalid Ticket Code")
    else Ticket status == VOID
        SVC-->>CTRL: CheckInResponse(VOID, danger, "Ticket Cancelled")
    else Ticket status == USED
        SVC-->>CTRL: CheckInResponse(ALREADY_USED, warning, "Already Checked In at [Timestamp]")
    else Ticket status == VALID
        SVC->>SVC: ticket.markAsUsed() (status -> USED, checkedInAt = NOW())
        SVC->>TKTREPO: save(ticket)
        SVC-->>CTRL: CheckInResponse(APPROVED, success, "Check-In Approved")
    end

    CTRL-->>JS: 200 OK (CheckInResponse JSON)
    JS-->>Org: Render color-coded Bootstrap alert & refresh roster on APPROVED
```
