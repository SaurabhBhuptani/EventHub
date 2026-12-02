# EventHub — Academic Event Management & Group Ticketing Platform

EventHub is a decoupled, two-server web application built for academic campuses. It separates a pure **Java 26 + Spring Boot REST API** (`/backend`) from a standalone **HTML5 + Bootstrap 5 + Vanilla JS** client (`/frontend`) styled with a light pastel Material 3 theme.

---

## 1. Prerequisites

- **Java Development Kit:** Java 26 (`26.0.2`)
- **Database:** MySQL `9.7.1` (with MySQL CLI or MySQL Workbench)
- **Editor & Static Server:** Visual Studio Code with the **Live Server** extension (`ritwickdey.LiveServer`)
- **Build Tool:** Included Maven Wrapper (`backend/mvnw` / `backend/mvnw.cmd`) — no global Maven installation required.

---

## 2. Database Setup (MySQL 9.7.1)

Run the three SQL scripts in order using **MySQL Workbench** or the **MySQL CLI**:

```powershell
mysql -u root -p < database/01_create_database.sql
mysql -u root -p < database/02_schema.sql
mysql -u root -p < database/03_seed_data.sql
```

1. `database/01_create_database.sql` — Creates `eventhub_db` (`utf8mb4`).
2. `database/02_schema.sql` — Creates all 8 tables (`users`, `attendees`, `organizers`, `events`, `bookings`, `tickets`, `payments`, `refunds`) with foreign keys, indexes, and check constraints.
3. `database/03_seed_data.sql` — Inserts 2 Organizers, 4 Attendees with UIDs, 5 academic events, and sample bookings/tickets/payments.

---

## 3. Backend Configuration

Open `backend/src/main/resources/application.properties` and update lines **9–11** to match your local MySQL instance:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/eventhub_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

- Default backend port: `server.port=8080` (line 5).

---

## 4. Running Both Servers

### Server 1 — Spring Boot REST API (`http://localhost:8080`)
From the project root, run:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

*(Alternatively, run `EventhubApplication.java` from the VS Code Spring Boot Dashboard.)*

### Server 2 — Standalone Frontend (`http://localhost:5500`)
1. Open the `EventHub` workspace in VS Code.
2. Right-click `frontend/index.html` and choose **Open with Live Server**.
3. Ensure your browser opens **`http://localhost:5500/frontend/index.html`** (or `http://localhost:5500/index.html` depending on your Live Server root).

> **Important Cookie Note:** Always access both servers using `localhost` (do **not** mix `127.0.0.1` for the frontend and `localhost` for the backend). Using the same `localhost` hostname ensures the browser attaches the `JSESSIONID` `HttpSession` cookie on every `fetch(..., { credentials: 'include' })` call.

---

## 5. REST API Endpoint Reference

| Method | Endpoint | Role | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/signup` | Public | Register a new `ATTENDEE` (generates UID) or `ORGANIZER` |
| `POST` | `/api/auth/login` | Public | Authenticate credentials and establish `HttpSession` |
| `POST` | `/api/auth/logout` | Public | Invalidate current `HttpSession` |
| `GET` | `/api/auth/me` | Authenticated | Return current logged-in user profile & role |
| `PUT` | `/api/auth/profile` | Authenticated | Update editable profile fields for Attendee or Organizer |
| `GET` | `/api/events/categories` | Public | List all `EventCategory` enum values and display names |
| `GET` | `/api/events/{eventId}` | Public | Fetch single event details |
| `GET` | `/api/attendee/events/available` | `ATTENDEE` | List `OPEN`, upcoming events with seats (optional `?category=`) |
| `GET` | `/api/attendee/tickets/registered` | `ATTENDEE` | List active/upcoming tickets (`VALID` / `USED`) |
| `GET` | `/api/attendee/tickets/completed` | `ATTENDEE` | List completed events with `Attended` / `Unattended` status |
| `GET` | `/api/attendee/tickets/cancelled-by-organizer` | `ATTENDEE` | List events cancelled by an organizer (100% refunded) |
| `GET` | `/api/attendee/refunds` | `ATTENDEE` | List all refund records for the logged-in attendee |
| `GET` | `/api/attendee/tickets/{ticketCode}` | `ATTENDEE` | Fetch a single digital ticket by code |
| `POST` | `/api/bookings` | `ATTENDEE` | Create a group booking via UIDs + simulated payment |
| `POST` | `/api/bookings/{bookingId}/cancel` | `ATTENDEE` | Cancel booking (initiator only, before start, no `USED` tickets) |
| `GET` | `/api/organizer/events` | `ORGANIZER` | List organizer's own events with occupancy & revenue |
| `GET` | `/api/organizer/events/{eventId}` | `ORGANIZER` | Fetch a single event owned by the organizer |
| `POST` | `/api/organizer/events` | `ORGANIZER` | Create a new academic event |
| `PUT` | `/api/organizer/events/{eventId}` | `ORGANIZER` | Edit an existing event (`newTotalSeats >= bookedSeats`) |
| `PATCH` | `/api/organizer/events/{eventId}/status` | `ORGANIZER` | Transition status (`OPEN`, `CLOSED`, `COMPLETED`, `CANCELLED`) |
| `GET` | `/api/organizer/events/{eventId}/roster` | `ORGANIZER` | Fetch full attendee roster for an event |
| `POST` | `/api/organizer/events/{eventId}/checkin` | `ORGANIZER` | Verify ticket code and transition `VALID` -> `USED` |

---

## 6. Seeded Demo Credentials

All seeded accounts use the password: **`password123`**

### Organizers
| Name | Email | Organization |
| :--- | :--- | :--- |
| Dr. Ananya Sharma | `ananya.org@university.edu` | Department of Computer Science |
| Prof. Vikram Rao | `vikram.org@university.edu` | ACM Student Chapter |

### Attendees
| Name | Email | Permanent UID |
| :--- | :--- | :--- |
| Aarav Patel | `aarav@student.edu` | `EH-U7K92M` |
| Diya Nair | `diya@student.edu` | `EH-U4P81X` |
| Rohan Verma | `rohan@student.edu` | `EH-U9M23Q` |
| Meera Iyer | `meera@student.edu` | `EH-U5R64T` |

---

## 7. Academic Review (Viva) Demo Script

1. **Sign Up & Copy UID:** Open `signup.html`, create a new Attendee account, navigate to **My Profile & UID** (`attendee/profile.html`), and click **Copy UID**.
2. **Group Booking via UID:** Log in as `aarav@student.edu`, open **Available Events** on `attendee/dashboard.html`, select **Full-Stack Spring Boot & REST Workshop**, set seats to `2`, enter `EH-U9M23Q` (or your newly copied UID) for Seat 2, choose `UPI`, and submit.
3. **Inspect JSON in Browser DevTools:** Open **DevTools → Network** tab during booking to verify the `POST /api/bookings` JSON request/response payloads and the `JSESSIONID` cookie.
4. **Organizer Check-In Console:** Log out and log in as `ananya.org@university.edu`. Open **Check-In & Roster** on **AI Systems & Responsible Agents**, enter ticket code `EH-T10001` (green **Check-In Approved**), submit `EH-T10001` again (yellow **Already Checked In**), and test an invalid code (red **Invalid Ticket Code**).
5. **Booking Cancellation:** Log back in as `aarav@student.edu`, open **Registered Events**, and click **Cancel Booking** on an un-checked-in booking to verify tickets transition to `VOID` and `availableSeats` is restored.

---

## 8. OOAD-to-Code Traceability Table

| OOAD Principle | Implementation in EventHub | File Path & Key Symbols |
| :--- | :--- | :--- |
| **Generalization (JOINED Inheritance)** | Abstract `User` superclass extended by `Attendee` and `Organizer` using `@Inheritance(strategy = InheritanceType.JOINED)` | `backend/src/main/java/com/eventhub/eventhub/model/User.java`, `Attendee.java`, `Organizer.java` |
| **Encapsulation** | `Event.availableSeats` has no public setter; mutated only via guarded domain methods | `backend/src/main/java/com/eventhub/eventhub/model/Event.java` (`reserveSeats()`, `releaseSeats()`, `updateTotalSeats()`) |
| **Composition (`*--`)** | `Booking *-- Ticket` lifecycle ownership with `CascadeType.ALL` and `orphanRemoval = true` | `backend/src/main/java/com/eventhub/eventhub/model/Booking.java` (`tickets`, `addTicket()`) |
| **Association** | `Organizer` 1-to-many `Event`; `Ticket` associates `Event` and `Attendee` | `backend/src/main/java/com/eventhub/eventhub/model/Event.java`, `Ticket.java` |
| **Polymorphism & Realization** | `PaymentService` interface realized by `SimulatedPaymentGateway`, injected via interface | `backend/src/main/java/com/eventhub/eventhub/service/PaymentService.java`, `impl/SimulatedPaymentGateway.java`, `BookingService.java` |
| **Single Responsibility Principle (SRP)** | Distinct service classes for Auth, Event, Booking, Ticket, Check-In, and Payment | `backend/src/main/java/com/eventhub/eventhub/service/*.java` |
| **State Transition Enforcement** | Explicit guard methods enforcing valid lifecycle transitions on `Event`, `Booking`, and `Ticket` | `Event.java` (`open()`, `close()`, `markCompleted()`, `cancel()`), `Booking.java` (`cancel()`), `Ticket.java` (`markAsUsed()`, `voidTicket()`) |
