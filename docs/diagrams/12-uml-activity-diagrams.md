# UML Activity Diagrams

These Activity Diagrams model the end-to-end control flow of **Group Booking via UIDs** (`BookingService.createBooking`) and **Ticket Check-In Verification** (`CheckInService.checkInTicket`).

## 1. Group Booking & Payment Activity

```mermaid
flowchart TD
    Start(["Start: Attendee opens booking.html?eventId=X"]) --> SelectSeats["Select Seat Count N and Enter Additional UIDs (2..N)"]
    SelectSeats --> CheckPrice{"ticketPrice > 0?"}
    CheckPrice -- "No (Free)" --> SetFree["Set method = FREE"]
    CheckPrice -- "Yes (Paid)" --> EnterPay["Enter UPI ID or 16-Digit Card + Expiry + CVV"]
    EnterPay --> Submit["Submit POST /api/bookings"]
    SetFree --> Submit
    Submit --> ValidEvent{"Event OPEN & Future Start?"}
    ValidEvent -- "No" --> Err1["Throw BusinessException"]
    ValidEvent -- "Yes" --> ValidUIDs{"All UIDs Exist, Unique, & Not Registered?"}
    ValidUIDs -- "No" --> Err2["Throw BusinessException"]
    ValidUIDs -- "Yes" --> ValidPay{"Payment Details Valid?"}
    ValidPay -- "No" --> Err3["Throw BusinessException"]
    ValidPay -- "Yes" --> Reserve["Event.reserveSeats(N)"]
    Reserve --> CreateTkt["Create Booking + N Tickets (VALID)"]
    CreateTkt --> Gateway["SimulatedPaymentGateway.processPayment()"]
    Gateway --> Save["Save Booking (cascades Tickets & Payment)"]
    Save --> End(["End: Show Booking Ref, TXN ID & Ticket Links"])
```

## 2. Organizer Check-In Activity

```mermaid
flowchart TD
    Start(["Start: Organizer opens checkin.html?eventId=X"]) --> EnterCode["Enter Ticket Code (EH-XXXXXX)"]
    EnterCode --> CallAPI["POST /api/organizer/events/{eventId}/checkin"]
    CallAPI --> OwnCheck{"Organizer Owns Event?"}
    OwnCheck -- "No" --> Forbidden["403 Forbidden"]
    OwnCheck -- "Yes" --> Lookup{"Ticket Exists & Matches eventId?"}
    Lookup -- "No" --> RedInvalid["Alert (Red): Invalid Ticket Code"]
    Lookup -- "Yes" --> StatusCheck{"Ticket Status?"}
    StatusCheck -- "VOID" --> RedVoid["Alert (Red): Ticket Cancelled"]
    StatusCheck -- "USED" --> YellowUsed["Alert (Yellow): Already Checked In at Timestamp"]
    StatusCheck -- "VALID" --> MarkUsed["Ticket.markAsUsed() -> Status = USED"]
    MarkUsed --> SaveTkt["Save Ticket & Refresh Roster"]
    SaveTkt --> GreenOK["Alert (Green): Check-In Approved"]
```
