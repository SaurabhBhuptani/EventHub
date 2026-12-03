# Entity-Relationship (ER) Diagram

This ER Diagram matches `database/02_schema.sql` 1-to-1 for all 8 MySQL tables in `eventhub_db`.

```mermaid
erDiagram
    users {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar role
    }

    attendees {
        bigint id PK,FK
        varchar uid UK
        varchar phone
    }

    organizers {
        bigint id PK,FK
        varchar organization_name
        varchar contact_phone
    }

    events {
        bigint id PK
        bigint organizer_id FK
        varchar title
        varchar category
        text description
        varchar venue
        datetime start_date_time
        datetime end_date_time
        double ticket_price
        int cancellation_refund_percent
        int total_seats
        int available_seats
        varchar status
        datetime created_at
    }

    bookings {
        bigint id PK
        varchar booking_reference UK
        bigint event_id FK
        bigint initiator_id FK
        int seat_count
        double total_amount
        varchar status
        datetime booked_at
    }

    tickets {
        bigint id PK
        varchar ticket_code UK
        bigint booking_id FK
        bigint event_id FK
        bigint attendee_id FK
        varchar status
        datetime checked_in_at
    }

    payments {
        bigint id PK
        bigint booking_id UK,FK
        varchar transaction_id UK
        double amount
        varchar method
        varchar status
        datetime paid_at
    }

    refunds {
        bigint id PK
        bigint booking_id UK,FK
        bigint attendee_id FK
        bigint event_id FK
        double original_amount
        int refund_percentage
        double refund_amount
        varchar reason
        varchar status
        datetime refunded_at
    }

    users ||--o| attendees : "JOINED subclass"
    users ||--o| organizers : "JOINED subclass"
    organizers ||--o{ events : "creates"
    events ||--o{ bookings : "has"
    attendees ||--o{ bookings : "initiates"
    bookings ||--|{ tickets : "composes"
    events ||--o{ tickets : "for event"
    attendees ||--o{ tickets : "issued to"
    bookings ||--|| payments : "settled by"
    bookings ||--o| refunds : "refunded by"
    attendees ||--o{ refunds : "credited to"
    events ||--o{ refunds : "associated with"
```
