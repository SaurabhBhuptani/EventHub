# UML Class Diagram (Domain Model & Service Realization)

This Class Diagram strictly reflects the Java classes, fields, methods, enums, and OOAD relationships in `backend/src/main/java/com/eventhub/eventhub/`.

```mermaid
classDiagram
    class User {
        <<abstract>>
        -Long id
        -String name
        -String email
        -String passwordHash
        -Role role
        #User(String name, String email, String passwordHash, Role role)
    }

    class Attendee {
        -String uid
        -String phone
        +Attendee(String name, String email, String passwordHash, String uid, String phone)
    }

    class Organizer {
        -String organizationName
        -String contactPhone
        +Organizer(String name, String email, String passwordHash, String organizationName, String contactPhone)
    }

    class Event {
        -Long id
        -Organizer organizer
        -String title
        -EventCategory category
        -String description
        -String venue
        -LocalDateTime startDateTime
        -LocalDateTime endDateTime
        -double ticketPrice
        -int cancellationRefundPercent
        -int totalSeats
        -int availableSeats
        -EventStatus status
        -LocalDateTime createdAt
        +reserveSeats(int count) void
        +releaseSeats(int count) void
        +updateTotalSeats(int newTotalSeats) void
        +getBookedSeats() int
        +open() void
        +close() void
        +markCompleted() void
        +cancel() void
    }

    class Booking {
        -Long id
        -String bookingReference
        -Event event
        -Attendee initiator
        -int seatCount
        -double totalAmount
        -BookingStatus status
        -LocalDateTime bookedAt
        -List~Ticket~ tickets
        -Payment payment
        +addTicket(Ticket ticket) void
        +cancel() void
        +cancelByEventCancellation() void
    }

    class Ticket {
        -Long id
        -String ticketCode
        -Booking booking
        -Event event
        -Attendee attendee
        -TicketStatus status
        -LocalDateTime checkedInAt
        +markAsUsed() void
        +voidTicket() void
    }

    class Payment {
        -Long id
        -Booking booking
        -String transactionId
        -double amount
        -PaymentMethod method
        -PaymentStatus status
        -LocalDateTime paidAt
    }

    class Refund {
        -Long id
        -Booking booking
        -Attendee attendee
        -Event event
        -double originalAmount
        -int refundPercentage
        -double refundAmount
        -RefundReason reason
        -RefundStatus status
        -LocalDateTime refundedAt
    }

    class PaymentService {
        <<interface>>
        +processPayment(Booking booking, double amount, PaymentMethod method) Payment
    }

    class SimulatedPaymentGateway {
        -PaymentRepository paymentRepository
        +processPayment(Booking booking, double amount, PaymentMethod method) Payment
    }

    class BookingService {
        -BookingRepository bookingRepository
        -AttendeeRepository attendeeRepository
        -TicketRepository ticketRepository
        -EventService eventService
        -TicketService ticketService
        -PaymentService paymentService
        -RefundService refundService
        +createBooking(Long initiatorId, BookingRequest request) BookingResponse
        +cancelBooking(Long initiatorId, Long bookingId) BookingResponse
    }

    class EventService {
        +getCategories() List~CategoryResponse~
        +getAvailableEvents(EventCategory category) List~EventResponse~
        +getOrganizerEvents(Long organizerId) List~EventResponse~
        +createEvent(Long organizerId, EventRequest request) EventResponse
        +updateEvent(Long organizerId, Long eventId, EventRequest request) EventResponse
        +updateEventStatus(Long organizerId, Long eventId, EventStatus targetStatus) EventResponse
    }

    class AuthService {
        +signup(SignupRequest request) UserResponse
        +login(LoginRequest request) UserResponse
        +getUserProfile(Long userId) UserResponse
        +updateProfile(Long userId, UpdateProfileRequest request) UserResponse
    }

    class TicketService {
        +getAttendeeRegisteredTickets(Long attendeeId) List~TicketResponse~
        +getAttendeeCompletedTickets(Long attendeeId) List~TicketResponse~
        +getAttendeeCancelledByOrganizerTickets(Long attendeeId) List~TicketResponse~
        +getTicketByCodeForAttendee(Long attendeeId, String ticketCode) TicketResponse
    }

    class CheckInService {
        +getEventRoster(Long organizerId, Long eventId) List~RosterItemResponse~
        +checkInTicket(Long organizerId, Long eventId, String rawTicketCode) CheckInResponse
    }

    class RefundService {
        +issueRefund(Booking booking, int refundPercentage, RefundReason reason) Refund
        +getAttendeeRefunds(Long attendeeId) List~RefundResponse~
    }

    User <|-- Attendee : JOINED Inheritance
    User <|-- Organizer : JOINED Inheritance
    Organizer "1" --> "0..*" Event : organizes
    Attendee "1" --> "0..*" Booking : initiates
    Event "1" --> "0..*" Booking : receives
    Booking "1" *-- "1..*" Ticket : Composition
    Event "1" --> "0..*" Ticket : issued for
    Attendee "1" --> "0..*" Ticket : holds
    Booking "1" -- "1" Payment : paid via
    Booking "1" -- "0..1" Refund : refunded via
    Attendee "1" --> "0..*" Refund : receives
    Event "1" --> "0..*" Refund : triggers

    PaymentService <|.. SimulatedPaymentGateway : realizes
    BookingService --> PaymentService : uses
    BookingService --> RefundService : uses
    BookingService --> EventService : uses
    BookingService --> TicketService : uses
    EventService --> RefundService : uses
    CheckInService --> EventService : uses
```

## Domain Enums

```mermaid
classDiagram
    class Role {
        <<enumeration>>
        ATTENDEE
        ORGANIZER
    }
    class EventCategory {
        <<enumeration>>
        EXPERT_TALK
        CLUB_EVENT
        WORKSHOP
        SEMINAR
        HACKATHON
        CULTURAL
        SPORTS
        OTHER
        -String displayName
        +getDisplayName() String
    }
    class EventStatus {
        <<enumeration>>
        OPEN
        CLOSED
        COMPLETED
        CANCELLED
    }
    class BookingStatus {
        <<enumeration>>
        CONFIRMED
        CANCELLED
    }
    class TicketStatus {
        <<enumeration>>
        VALID
        USED
        VOID
    }
    class PaymentMethod {
        <<enumeration>>
        CARD
        UPI
        FREE
    }
    class PaymentStatus {
        <<enumeration>>
        SUCCESS
        FAILED
    }
    class RefundReason {
        <<enumeration>>
        EVENT_CANCELLED_BY_ORGANIZER
        BOOKING_CANCELLED_BY_ATTENDEE
    }
    class RefundStatus {
        <<enumeration>>
        PROCESSED
    }
```
