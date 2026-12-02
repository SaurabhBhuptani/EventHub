-- =============================================================================
-- EventHub: 02_schema.sql
-- Full DDL for all 7 tables, foreign keys, indexes, and constraints.
-- Compatible with MySQL 9.7.1
-- =============================================================================

USE eventhub_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS refunds;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS attendees;
DROP TABLE IF EXISTS organizers;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Base User Table (OOAD: Generalization Superclass - JOINED Inheritance)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ATTENDEE', 'ORGANIZER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Attendee Subclass Table
CREATE TABLE attendees (
    id BIGINT PRIMARY KEY,
    uid VARCHAR(12) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    CONSTRAINT uq_attendees_uid UNIQUE (uid),
    CONSTRAINT fk_attendees_user FOREIGN KEY (id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Organizer Subclass Table
CREATE TABLE organizers (
    id BIGINT PRIMARY KEY,
    organization_name VARCHAR(160) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    CONSTRAINT fk_organizers_user FOREIGN KEY (id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Events Table (OOAD: Association with Organizer, Encapsulated available_seats)
CREATE TABLE events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    organizer_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(30) NOT NULL,
    description TEXT NOT NULL,
    venue VARCHAR(200) NOT NULL,
    start_date_time DATETIME NOT NULL,
    end_date_time DATETIME NOT NULL,
    ticket_price DOUBLE NOT NULL DEFAULT 0,
    cancellation_refund_percent INT NOT NULL DEFAULT 50,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_events_organizer FOREIGN KEY (organizer_id) REFERENCES organizers (id) ON DELETE RESTRICT,
    CONSTRAINT chk_events_category CHECK (category IN (
        'EXPERT_TALK', 'CLUB_EVENT', 'WORKSHOP', 'SEMINAR', 'HACKATHON', 'CULTURAL', 'SPORTS', 'OTHER'
    )),
    CONSTRAINT chk_events_status CHECK (status IN ('OPEN', 'CLOSED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_events_seats CHECK (total_seats >= 1 AND available_seats >= 0 AND available_seats <= total_seats),
    CONSTRAINT chk_events_price CHECK (ticket_price >= 0),
    CONSTRAINT chk_events_refund_pct CHECK (cancellation_refund_percent >= 0 AND cancellation_refund_percent <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_events_organizer ON events (organizer_id);
CREATE INDEX idx_events_status_start ON events (status, start_date_time);
CREATE INDEX idx_events_category ON events (category);

-- 5. Bookings Table (OOAD: Composition Parent for Tickets)
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(20) NOT NULL,
    event_id BIGINT NOT NULL,
    initiator_id BIGINT NOT NULL,
    seat_count INT NOT NULL,
    total_amount DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    booked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bookings_reference UNIQUE (booking_reference),
    CONSTRAINT fk_bookings_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_initiator FOREIGN KEY (initiator_id) REFERENCES attendees (id) ON DELETE RESTRICT,
    CONSTRAINT chk_bookings_status CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    CONSTRAINT chk_bookings_seat_count CHECK (seat_count >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_bookings_event ON bookings (event_id);
CREATE INDEX idx_bookings_initiator ON bookings (initiator_id);

-- 6. Tickets Table (OOAD: Composition Child of Booking, Links Event & Attendee)
CREATE TABLE tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_code VARCHAR(16) NOT NULL,
    booking_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'VALID',
    checked_in_at DATETIME NULL,
    CONSTRAINT uq_tickets_code UNIQUE (ticket_code),
    CONSTRAINT fk_tickets_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_tickets_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT fk_tickets_attendee FOREIGN KEY (attendee_id) REFERENCES attendees (id) ON DELETE RESTRICT,
    CONSTRAINT chk_tickets_status CHECK (status IN ('VALID', 'USED', 'VOID'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_tickets_booking ON tickets (booking_id);
CREATE INDEX idx_tickets_event ON tickets (event_id);
CREATE INDEX idx_tickets_attendee ON tickets (attendee_id);

-- 7. Payments Table (Simulated payment record)
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    transaction_id VARCHAR(20) NOT NULL,
    amount DOUBLE NOT NULL,
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    paid_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_payments_booking UNIQUE (booking_id),
    CONSTRAINT uq_payments_txn UNIQUE (transaction_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT chk_payments_method CHECK (method IN ('CARD', 'UPI', 'FREE')),
    CONSTRAINT chk_payments_status CHECK (status IN ('SUCCESS', 'FAILED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Refunds Table (100% on Organizer cancellation, event.cancellation_refund_percent on Attendee cancellation)
CREATE TABLE refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    original_amount DOUBLE NOT NULL,
    refund_percentage INT NOT NULL,
    refund_amount DOUBLE NOT NULL,
    reason VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSED',
    refunded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_refunds_booking UNIQUE (booking_id),
    CONSTRAINT fk_refunds_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_refunds_attendee FOREIGN KEY (attendee_id) REFERENCES attendees (id) ON DELETE RESTRICT,
    CONSTRAINT fk_refunds_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE RESTRICT,
    CONSTRAINT chk_refunds_pct CHECK (refund_percentage >= 0 AND refund_percentage <= 100),
    CONSTRAINT chk_refunds_reason CHECK (reason IN ('EVENT_CANCELLED_BY_ORGANIZER', 'BOOKING_CANCELLED_BY_ATTENDEE')),
    CONSTRAINT chk_refunds_status CHECK (status IN ('PROCESSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_refunds_attendee ON refunds (attendee_id);
CREATE INDEX idx_refunds_event ON refunds (event_id);
