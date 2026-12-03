# UML Use Case Diagram

This Use Case Diagram models all implemented capabilities for **Attendee** and **Organizer** in EventHub. (Admin role and Email/OTP services are intentionally out of scope.)

```mermaid
flowchart LR
    ATT(["Attendee"])
    ORG(["Organizer"])

    subgraph EventHub["EventHub System"]
        UC1("Sign Up / Log In / Log Out")
        UC2("View & Edit Profile")
        UC3("Copy Permanent UID (EH-UXXXXX)")
        UC4("Browse & Filter Available Events")
        UC5("Group Book Seats via Attendee UIDs")
        UC6("Validate & Pay via UPI / CARD / FREE")
        UC7("View Digital Ticket & Copy Code")
        UC8("Cancel Booking & Receive Configured % Refund")
        UC9("View Completed, Cancelled-by-Organizer & Refunds Tabs")

        UC10("Create & Edit Academic Events + Refund %")
        UC11("Toggle OPEN / CLOSED Status")
        UC12("Mark COMPLETED (Auto-Void Unused Tickets)")
        UC13("Cancel Event (Cascade Void + 100% Refunds)")
        UC14("View Attendee Roster & Net Revenue")
        UC15("Verify Ticket Code & Check In Attendee")
    end

    ATT --- UC1
    ATT --- UC2
    ATT --- UC3
    ATT --- UC4
    ATT --- UC5
    UC5 -.->|includes| UC6
    ATT --- UC7
    ATT --- UC8
    ATT --- UC9

    ORG --- UC1
    ORG --- UC2
    ORG --- UC10
    ORG --- UC11
    ORG --- UC12
    ORG --- UC13
    ORG --- UC14
    ORG --- UC15
```
