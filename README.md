# Smart Community Assistance Platform

A backend platform that connects **families in need**, **volunteers**, **NGOs**, and **administrators** in one organized, transparent system — replacing ad-hoc help requests posted on social media with a trackable, accountable workflow.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![MongoDB](https://img.shields.io/badge/MongoDB-7-green)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## Table of Contents

- [Problem & Motivation](#problem--motivation)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Database Schema (ERD)](#database-schema-erd)
- [Request Lifecycle](#request-lifecycle)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [API Overview](#api-overview)
- [Security Model](#security-model)
- [Reports & Notifications](#reports--notifications)
- [Roadmap](#roadmap)
- [License](#license)

---

## Problem & Motivation

Today, when a family needs help — medical treatment, a wheelchair, school supplies, food, blood donation, transportation to a hospital — the request is usually posted on Facebook or sent informally to a charity. This causes real problems:

- Requests get lost or forgotten
- Multiple people unknowingly try to fulfill the same request
- There's no follow-up once help is promised
- No statistics or visibility into what's actually being solved
- No transparency for donors, volunteers, or the organizations involved

**Smart Community Assistance Platform** solves this by giving every request a full, trackable lifecycle — from submission, to admin approval, to a volunteer accepting and completing it, to a rating from the family.

## Features

**Four roles, one system:**

| Role | Capabilities |
|---|---|
| **Family** | Register, submit help requests (with category, priority, city, photos), track status, rate completed requests |
| **Volunteer** | Browse open requests, accept one, upload proof of completion |
| **NGO** | Browse and act on requests *(role scaffolded; NGO-specific workflows are a natural extension)* |
| **Admin** | Approve/reject requests, view platform-wide statistics, manage users |

**Platform capabilities:**

- 🔐 JWT-based authentication & role-based authorization
- 📋 Full request lifecycle with admin moderation
- 🤝 Volunteer assignment & completion tracking with proof-of-delivery photos
- ⭐ Post-completion ratings
- 📊 Admin statistics/reports (top city, most active volunteer, avg. completion time, category breakdown, completion rate)
- 📈 Family dashboard summary (total / pending / open / in-progress / completed / rejected / cancelled counts for the caller's own requests)
- 🔔 Real-time notifications (WebSocket) + persistent activity log
- 📎 Real file uploads (request photos, proof-of-completion photos)
- 🔍 Advanced filtering/search on requests (city, category, priority, status)
- 🔑 "Continue with Google" login (optional, disabled by default)
- 🐳 One-command Docker setup (app + MySQL + MongoDB)

## Tech Stack

| Layer | Technology |
|---|---|
| Language / Runtime | Java 17, Spring Boot 3.3.2 |
| Web | Spring Web (REST), Spring Validation |
| Security | Spring Security, JWT (jjwt), OAuth2 Client (Google) |
| Relational data | Spring Data JPA / Hibernate, MySQL 8 |
| Reporting | Spring JDBC (raw SQL for aggregate reports) |
| Document data | Spring Data MongoDB (activity logs, notifications) |
| Real-time | Spring WebSocket (STOMP over SockJS) |
| Logging | Log4j2 |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Maven |
| Containerization | Docker, Docker Compose |

## Architecture

```
┌─────────────┐      REST + JWT       ┌──────────────────────┐
│   Clients   │ ─────────────────────▶│   Spring Boot API     │
│ (web/mobile)│◀───────────────────── │  (this repository)    │
└─────────────┘   WebSocket (STOMP)   └──────────┬─────────────┘
                                                   │
                        ┌──────────────────────────┼──────────────────────────┐
                        ▼                          ▼                          ▼
                ┌───────────────┐         ┌────────────────┐         ┌────────────────┐
                │     MySQL      │         │    MongoDB      │         │  Local disk /   │
                │ users, requests│         │ activity_logs,  │         │  volume         │
                │ assignments,   │         │ notifications   │         │ (uploaded photos)│
                │ ratings        │         └────────────────┘         └────────────────┘
                └───────────────┘
```

- **MySQL / JPA** — core transactional data: users, requests, assignments, ratings
- **Spring JDBC** — bypasses JPA for read-heavy aggregate reports (top city, most active volunteer, etc.)
- **MongoDB** — flexible, high-write data: activity trail and in-app notifications
- **WebSocket** — pushes notifications to connected clients the instant they're created

## Database Schema (ERD)

```mermaid
erDiagram
  USERS ||--o{ REQUESTS : submits
  USERS ||--o{ REQUESTS : reviews
  USERS ||--o{ ASSIGNMENTS : volunteers
  REQUESTS ||--o| ASSIGNMENTS : "assigned to"
  REQUESTS ||--o| RATINGS : "rated by"
  REQUESTS ||--o{ REQUEST_IMAGES : has

  USERS {
    bigint id PK
    string name
    string email UK
    string password
    string phone
    string city
    string role
    string status
  }
  REQUESTS {
    bigint id PK
    string title
    string category
    string city
    string priority
    string status
    bigint user_id FK
    bigint reviewed_by FK
  }
  ASSIGNMENTS {
    bigint id PK
    bigint request_id FK
    bigint volunteer_id FK
    string status
    datetime assigned_at
    datetime completed_at
  }
  RATINGS {
    bigint id PK
    bigint request_id FK
    int stars
    string comment
  }
  REQUEST_IMAGES {
    bigint request_id FK
    string image_url
  }
```

> `ActivityLog` and `Notification` live in **MongoDB** as separate collections, linked only logically by `requestId` / `receiverId` (not real foreign keys), so they're not part of the relational ERD above.

## Request Lifecycle

```
PENDING ──(admin approve)──▶ OPEN ──(volunteer accepts)──▶ IN_PROGRESS ──(volunteer completes + proof)──▶ COMPLETED ──(family rates)
   │
   └──(admin reject)──▶ REJECTED
```

Every transition writes an entry to the MongoDB activity log and (where relevant) sends a notification to the family.

## Project Structure

```
smart-community-platform/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── src/main/java/com/smartcommunity/platform/
│   ├── SmartCommunityPlatformApplication.java
│   ├── config/          # SecurityConfig, WebConfig, WebSocketConfig
│   ├── controller/       # REST controllers (Auth, Requests, Volunteer, Family, Admin, Notifications)
│   ├── service/          # Service interfaces
│   ├── serviceimpl/       # Service implementations
│   ├── repository/       # Spring Data JPA repositories (MySQL)
│   ├── jdbc/             # Spring JDBC repository for aggregate reports
│   ├── mongo/            # MongoDB documents & repositories (logs, notifications)
│   ├── model/            # JPA entities + enums (Role, RequestStatus, Priority...)
│   ├── dto/               # Request/response DTOs
│   ├── security/          # JWT filter, JwtUtil, UserDetailsService, OAuth2 handler
│   ├── exception/         # Custom exceptions + global exception handler
│   └── util/              # Shared helpers (e.g. dynamic JPA specifications)
└── src/main/resources/
    ├── application.yml    # All configuration (MySQL, Mongo, JWT, mail, OAuth2, uploads)
    └── log4j2.xml          # Logging configuration
```

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.9+ (or use your IDE's bundled Maven)
- Docker & Docker Compose *(optional but recommended — spins up MySQL + MongoDB instantly)*

### 1. Clone & configure

```bash
git clone <your-fork-url>
cd smart-community-platform
cp .env.example .env
```

### 2. Start the databases

**Option A — Docker (recommended):**
```bash
docker compose up -d mysql mongo
```

**Option B — local installs:** install [MySQL](https://dev.mysql.com/downloads/mysql/) and [MongoDB Community Server](https://www.mongodb.com/try/download/community) and run them on their default ports (3306 / 27017) — `application.yml` already points to `localhost` with those defaults.

### 3. Run the app

```bash
mvn spring-boot:run
```

Or run everything — app included — in Docker:
```bash
docker compose up -d --build
```

### 4. Verify

```
GET http://localhost:8080/api/health
```
```json
{ "status": "UP", "service": "smart-community-platform", "timestamp": "..." }
```

Interactive API docs: **http://localhost:8080/swagger-ui.html**

> **Note:** the very first `ADMIN` account must be inserted directly into the database — public registration only creates `FAMILY`, `VOLUNTEER`, or `NGO` accounts.

## Environment Variables

See [`.env.example`](.env.example) for the full list. Key ones:

| Variable | Purpose | Default |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | MySQL connection | `localhost:3306` |
| `MONGO_HOST`, `MONGO_PORT`, `MONGO_DB` | MongoDB connection | `localhost:27017` |
| `JWT_SECRET`, `JWT_EXPIRATION_MS` | Token signing & lifetime | dev placeholder / 24h |
| `UPLOAD_DIR`, `MAX_UPLOAD_MB` | File storage location & size limit | `./uploads` / `5` |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Enable "Continue with Google" | *disabled unless set* |

Google OAuth2 is **off by default** — the relevant block in `application.yml` is commented out so the app always boots cleanly without Google credentials. Uncomment it and provide real values to enable it.

## API Overview

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register (Family auto-approved; NGO/Volunteer need admin approval) |
| POST | `/api/auth/login` | Public | Get a JWT |
| GET | `/api/auth/me` | Authenticated | Current user info |
| POST | `/api/requests` | Family/Admin | Create a request |
| GET | `/api/requests` | Authenticated | Search/filter requests (city, category, priority, status) |
| GET | `/api/requests/mine` | Authenticated | My submitted requests |
| GET | `/api/requests/mine/summary` | Authenticated | Dashboard summary counts for my own requests (total/pending/open/in-progress/completed/rejected/cancelled) |
| GET / PUT / DELETE | `/api/requests/{id}` | Owner/Admin | View, update, or delete a request |
| PUT | `/api/admin/requests/{id}/approve` | Admin | `PENDING → OPEN` |
| PUT | `/api/admin/requests/{id}/reject` | Admin | `PENDING → REJECTED` |
| POST | `/api/volunteer/requests/{id}/accept` | Volunteer | `OPEN → IN_PROGRESS` |
| POST | `/api/volunteer/requests/{id}/complete` | Volunteer | `IN_PROGRESS → COMPLETED` (with proof) |
| GET | `/api/volunteer/my-tasks` | Volunteer | My accepted requests |
| POST | `/api/family/requests/{id}/rate` | Family | Rate a completed request |
| POST | `/api/family/uploads/request-image` | Family | Upload a request photo |
| POST | `/api/volunteer/uploads/proof-image` | Volunteer | Upload a proof-of-completion photo |
| GET | `/api/admin/statistics` | Admin | Platform-wide reports |
| GET | `/api/admin/users` | Admin | List users (filter by role/status) |
| PUT | `/api/admin/users/{id}/approve` | Admin | Approve a pending NGO/Volunteer account |
| PUT | `/api/admin/users/{id}/ban` | Admin | Ban a user |
| GET | `/api/notifications` | Authenticated | My notifications |
| PUT | `/api/notifications/{id}/read` | Authenticated | Mark a notification read |

Full, always-current documentation: Swagger UI at `/swagger-ui.html`.

## Security Model

- **Stateless JWT** authentication (no server-side sessions)
- Passwords hashed with **BCrypt**
- Role-based route protection:
  - `/api/admin/**` → `ADMIN`
  - `/api/ngo/**` → `NGO` or `ADMIN`
  - `/api/volunteer/**` → `VOLUNTEER` or `ADMIN`
  - `/api/family/**` → `FAMILY` or `ADMIN`
- Ownership checks enforced at the service layer (e.g. a family can only edit its own `PENDING` requests)
- Uniform JSON error responses via a global exception handler

## Reports & Notifications

- **Reports** (`/api/admin/statistics`) run as raw SQL via Spring JDBC — top city by request volume, most active volunteer, average completion time, requests-by-category breakdown, and completion rate.
- **Notifications** are written to MongoDB *and* pushed live over WebSocket (`/topic/notifications/{userId}`) the moment a request changes state (approved, rejected, accepted, completed).
- **Activity log** — a lightweight MongoDB audit trail of every significant event (registration, login, request created/approved/rejected, volunteer accepted, request completed).

## Roadmap

Built in five phases; all complete:

- [x] **Phase 1** — Authentication, Spring Security, JWT
- [x] **Phase 2** — Request entity & full CRUD (JPA/Hibernate)
- [x] **Phase 3** — Volunteer accept/complete workflow + ratings
- [x] **Phase 4** — Reports (Spring JDBC) + notifications/activity log (MongoDB)
- [x] **Phase 5** — File uploads, WebSocket, Google OAuth2, full Docker packaging

**Possible next steps** (not part of the original scope):
- Transactional email on status changes (`spring-boot-starter-mail` is already a dependency)
- Map view of requests by city (lat/lng would need to be added to `Request`)
- Richer, per-field audit logging

## License

MIT — see [LICENSE](LICENSE) (add one before publishing, or replace with your preferred license).
