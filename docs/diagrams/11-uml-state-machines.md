# UML State Machine Diagrams

These State Machine Diagrams reflect the exact lifecycle guard methods implemented in `Event.java`, `Booking.java`, and `Ticket.java`.

## 1. Event Lifecycle (`EventStatus`)

```mermaid
stateDiagram-v2
    [*] --> OPEN : new Event()
    OPEN --> CLOSED : close()
    CLOSED --> OPEN : open()
    OPEN --> COMPLETED : markCompleted() + void unused VALID tickets
    CLOSED --> COMPLETED : markCompleted() + void unused VALID tickets
    OPEN --> CANCELLED : cancel() + cascade bookings & 100% refunds
    CLOSED --> CANCELLED : cancel() + cascade bookings & 100% refunds
    COMPLETED --> [*]
    CANCELLED --> [*]
```

## 2. Booking Lifecycle (`BookingStatus`)

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : new Booking()
    CONFIRMED --> CANCELLED : cancel() / cancelByEventCancellation()
    CANCELLED --> [*]
```

## 3. Ticket Lifecycle (`TicketStatus`)

```mermaid
stateDiagram-v2
    [*] --> VALID : new Ticket()
    VALID --> USED : markAsUsed() [Check-In]
    VALID --> VOID : voidTicket() [Booking/Event Cancel or Event Completed]
    USED --> [*]
    VOID --> [*]
```
