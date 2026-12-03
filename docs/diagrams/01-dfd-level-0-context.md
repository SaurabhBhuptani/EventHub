# Data Flow Diagram — Level 0 (Context Diagram)

This Context Diagram shows the **EventHub** system boundary and its interactions with the two external entities (`Attendee` and `Organizer`). Note that there is no Admin role and no external Email/OTP service.

```mermaid
flowchart LR
    ATT["Attendee (External Entity)"]
    ORG["Organizer (External Entity)"]
    SYS(("0. EventHub System"))

    ATT -->|"Signup / Login / Profile Updates"| SYS
    ATT -->|"Category Filter / Event Selection"| SYS
    ATT -->|"Group Booking Request (Seat Count, UIDs, CARD/UPI)"| SYS
    ATT -->|"Booking Cancellation Request"| SYS
    SYS -->|"Session Cookie, Permanent UID, Available Events"| ATT
    SYS -->|"Digital Tickets (EH-XXXXXX), Booking & Payment Receipt"| ATT
    SYS -->|"Refund Records & Cancelled-by-Organizer Notices"| ATT

    ORG -->|"Signup / Login / Profile Updates"| SYS
    ORG -->|"Create / Edit Event & Refund % Policy"| SYS
    ORG -->|"Status Transitions (OPEN / CLOSED / COMPLETED / CANCELLED)"| SYS
    ORG -->|"Ticket Code Verification Request"| SYS
    SYS -->|"Session Cookie, Event Occupancy & Net Revenue"| ORG
    SYS -->|"Attendee Roster & Check-In Outcome Alerts"| ORG
```
