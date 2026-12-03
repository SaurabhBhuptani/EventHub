# UML Component & Deployment Diagram (Two-Server Architecture)

This diagram illustrates the decoupled two-server deployment of **EventHub** (`frontend` on port `5500` and `backend` Spring Boot REST API on port `8080`) communicating via JSON + `JSESSIONID` `HttpSession` cookies, backed by MySQL `9.7.1` on port `3306`.

```mermaid
flowchart LR
    subgraph ClientTier["Client Tier (Browser)"]
        BR["Web Browser (HTML5 + Bootstrap 5 + Vanilla JS)"]
    end

    subgraph FrontendServer["Server 2: Static Frontend (Port 5500)"]
        HTML["HTML Pages (index, login, signup, attendee/*, organizer/*)"]
        APIJS["js/api.js (credentials: include)"]
        NAVJS["js/navbar.js + Page JS Modules"]
        CSS["css/style.css (Material 3 Pastel Theme)"]
    end

    subgraph BackendServer["Server 1: Spring Boot REST API (Port 8080)"]
        CORS["CorsConfig (localhost:5500 & 127.0.0.1:5500)"]
        INT["AuthInterceptor (OPTIONS passthrough, 401/403 JSON)"]
        CTRL["REST Controllers (Auth, Event, Attendee, Booking, OrganizerEvent, CheckIn)"]
        SVC["Services (Auth, Event, Booking, Ticket, CheckIn, Refund, SimulatedPaymentGateway)"]
        JPA["Spring Data JPA Repositories (8 Repositories)"]
    end

    subgraph DatabaseServer["Database Tier (Port 3306)"]
        MYSQL[("MySQL 9.7.1 (eventhub_db)")]
    end

    BR -->|"Loads static assets"| FrontendServer
    APIJS -->|"fetch() JSON + JSESSIONID Cookie"| CORS
    CORS --> INT
    INT --> CTRL
    CTRL --> SVC
    SVC --> JPA
    JPA -->|"JDBC (mysql-connector-j)"| MYSQL
```
