# Data Flow Diagram — Level 1

This Level 1 DFD decomposes **EventHub** into its 5 core backend processes (`AuthService`, `EventService`, `BookingService` + `PaymentService`, `RefundService`, `TicketService` + `CheckInService`) and 6 logical data stores matching `database/02_schema.sql`.

```mermaid
flowchart TB
    ATT["Attendee"]
    ORG["Organizer"]

    P1(("1.0 Auth & Profile Management"))
    P2(("2.0 Event Lifecycle Management"))
    P3(("3.0 Group Booking & Simulated Payment"))
    P4(("4.0 Cancellation & Refund Processing"))
    P5(("5.0 Ticket & Check-In Management"))

    D1[("D1: users / attendees / organizers")]
    D2[("D2: events")]
    D3[("D3: bookings")]
    D4[("D4: tickets")]
    D5[("D5: payments")]
    D6[("D6: refunds")]

    ATT -->|"Signup / Login / Profile Edit"| P1
    ORG -->|"Signup / Login / Profile Edit"| P1
    P1 <-->|"Read / Write User & Role Records"| D1
    P1 -->|"UserResponse + HttpSession"| ATT
    P1 -->|"UserResponse + HttpSession"| ORG

    ORG -->|"Create / Edit Event / Toggle Status"| P2
    P2 <-->|"Read / Write Events & Seat Counts"| D2
    ATT -->|"Browse Available Events (Category)"| P2
    P2 -->|"EventResponse + Net Revenue"| ORG
    P2 -->|"Open Upcoming Event Listings"| ATT

    ATT -->|"BookingRequest (eventId, seatCount, UIDs, payment)"| P3
    P3 -->|"Validate Attendee UIDs"| D1
    P3 <-->|"Check & Reserve availableSeats"| D2
    P3 -->|"Save Booking"| D3
    P3 -->|"Issue Tickets (VALID)"| D4
    P3 -->|"Record Payment (SUCCESS)"| D5
    P3 -->|"BookingResponse + Ticket Codes"| ATT

    ATT -->|"Cancel Booking Request"| P4
    ORG -->|"Cancel Event (CASCADE)"| P4
    P4 <-->|"Update Booking Status (CANCELLED)"| D3
    P4 <-->|"Void VALID Tickets (VOID)"| D4
    P4 <-->|"Release Seats (releaseSeats)"| D2
    P4 -->|"Create Refund (100% or event %)"| D6
    P4 -->|"RefundResponse / Cancellation Confirmation"| ATT

    ATT -->|"View Registered / Completed / Cancelled Tickets"| P5
    ORG -->|"View Roster / Submit Ticket Code"| P5
    P5 <-->|"Read / Mark USED or VOID"| D4
    P5 -->|"Read Event Ownership & Dates"| D2
    P5 -->|"Read Refund History"| D6
    P5 -->|"TicketResponse / Refunds"| ATT
    P5 -->|"RosterItemResponse / CheckInResponse"| ORG
```
