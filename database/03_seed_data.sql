-- =============================================================================
-- EventHub: 03_seed_data.sql
-- Realistic academic demo data for immediate testing & viva demonstration.
-- All demo accounts share the password: password123
-- =============================================================================

USE eventhub_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE refunds;
TRUNCATE TABLE payments;
TRUNCATE TABLE tickets;
TRUNCATE TABLE bookings;
TRUNCATE TABLE events;
TRUNCATE TABLE attendees;
TRUNCATE TABLE organizers;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Users (BCrypt hash of 'password123')
INSERT INTO users (id, name, email, password_hash, role) VALUES
(1, 'Dr. Ananya Sharma', 'ananya.org@university.edu', '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ORGANIZER'),
(2, 'Prof. Vikram Rao',  'vikram.org@university.edu', '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ORGANIZER'),
(3, 'Aarav Patel',       'aarav@student.edu',         '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ATTENDEE'),
(4, 'Diya Nair',         'diya@student.edu',          '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ATTENDEE'),
(5, 'Rohan Verma',       'rohan@student.edu',         '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ATTENDEE'),
(6, 'Meera Iyer',        'meera@student.edu',         '$2a$10$Vk0tbgnNNMASiDcp7tQs.eCskqgSUSl.i6Yt9P9H8VyScH/7OoqIW', 'ATTENDEE');

-- 2. Organizers
INSERT INTO organizers (id, organization_name, contact_phone) VALUES
(1, 'Department of Computer Science', '+91-98201-11001'),
(2, 'ACM Student Chapter',            '+91-98201-22002');

-- 3. Attendees with permanent UIDs
INSERT INTO attendees (id, uid, phone) VALUES
(3, 'EH-U7K92M', '+91-98111-10001'),
(4, 'EH-U4P81X', '+91-98111-10002'),
(5, 'EH-U9M23Q', '+91-98111-10003'),
(6, 'EH-U5R64T', '+91-98111-10004');

-- 4. Academic Events
INSERT INTO events (id, organizer_id, title, category, description, venue, start_date_time, end_date_time, ticket_price, cancellation_refund_percent, total_seats, available_seats, status, created_at) VALUES
(1, 1, 'AI Systems & Responsible Agents', 'EXPERT_TALK',
 'Keynote talk on designing reliable multi-agent architectures and evaluating LLM safety in production.',
 'Main Auditorium, Block A',
 DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 5 DAY), INTERVAL 2 HOUR),
 250.00, 75, 80, 78, 'OPEN', NOW()),

(2, 2, 'ACM Coding Night & Lightning Talks', 'CLUB_EVENT',
 'An evening of rapid problem-solving, peer code reviews, and 5-minute student lightning talks.',
 'Innovation Lab 204',
 DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 8 DAY), INTERVAL 3 HOUR),
 0.00, 100, 60, 59, 'OPEN', NOW()),

(3, 1, 'Full-Stack Spring Boot & REST Workshop', 'WORKSHOP',
 'Hands-on session covering layered architecture, JPA inheritance, and decoupled REST APIs.',
 'CS Seminar Hall 101',
 DATE_ADD(NOW(), INTERVAL 12 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 12 DAY), INTERVAL 4 HOUR),
 150.00, 50, 40, 40, 'OPEN', NOW()),

(4, 2, 'Campus Innovation Hackathon 2026', 'HACKATHON',
 '24-hour team hackathon focused on campus sustainability, accessibility, and smart classrooms.',
 'Central Atrium',
 DATE_ADD(NOW(), INTERVAL 18 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 19 DAY), INTERVAL 0 HOUR),
 500.00, 60, 100, 100, 'OPEN', NOW()),

(5, 1, 'Cloud Native Architecture Seminar', 'SEMINAR',
 'Introductory seminar on containers, service observability, and resilient database patterns.',
 'CS Seminar Hall 102',
 DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 10 DAY), INTERVAL 2 HOUR),
 0.00, 100, 50, 48, 'COMPLETED', DATE_SUB(NOW(), INTERVAL 20 DAY));

-- 5. Sample Bookings
INSERT INTO bookings (id, booking_reference, event_id, initiator_id, seat_count, total_amount, status, booked_at) VALUES
(1, 'BK-DEMO01', 1, 3, 2, 500.00, 'CONFIRMED', NOW()),
(2, 'BK-DEMO02', 2, 3, 1, 0.00,   'CONFIRMED', NOW()),
(3, 'BK-DEMO03', 5, 3, 2, 0.00,   'CONFIRMED', DATE_SUB(NOW(), INTERVAL 15 DAY));

-- 6. Sample Tickets (Note: unused ticket 5 for completed event 5 is VOID)
INSERT INTO tickets (id, ticket_code, booking_id, event_id, attendee_id, status, checked_in_at) VALUES
(1, 'EH-T10001', 1, 1, 3, 'VALID', NULL),
(2, 'EH-T10002', 1, 1, 4, 'VALID', NULL),
(3, 'EH-T20001', 2, 2, 3, 'VALID', NULL),
(4, 'EH-T50001', 3, 5, 3, 'USED',  DATE_SUB(NOW(), INTERVAL 10 DAY)),
(5, 'EH-T50002', 3, 5, 4, 'VOID',  NULL);

-- 7. Sample Payments
INSERT INTO payments (id, booking_id, transaction_id, amount, method, status, paid_at) VALUES
(1, 1, 'TXN-DEMO01', 500.00, 'UPI',  'SUCCESS', NOW()),
(2, 2, 'TXN-DEMO02', 0.00,   'FREE', 'SUCCESS', NOW()),
(3, 3, 'TXN-DEMO03', 0.00,   'FREE', 'SUCCESS', DATE_SUB(NOW(), INTERVAL 15 DAY));
