# GigConnect — Gig Worker ↔ Work Giver Platform (v1.0)

A full-stack gig marketplace connecting **Workers** with **Work Givers** (businesses/individuals needing temporary help). Built with Java 21, Spring Boot 3, and React.

## Overview

GigConnect lets Work Givers post short-term jobs (e.g., restaurant helper, electrician) and Workers browse, apply, get selected, complete work, and receive ratings.

## Features (v1.0)

- User registration & stateless JWT authentication (`ROLE_WORKER`, `ROLE_WORK_GIVER`)
- Worker & Work Giver profiles with skills and availability status
- Job posting, discovery, and filtering (category, location, budget, duration)
- Applications with accept, reject, and withdraw flows
- Concurrency-safe worker selection (`@Lock` / pessimistic write lock)
- Job lifecycle: `OPEN` → `WORKER_SELECTED` → `IN_PROGRESS` → `COMPLETED` (plus `CANCELLED`)
- Ratings and reviews after job completion
- Automatic demo seed data on startup
- React + Vite frontend with role-based dashboards

## Technology Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.3.5, Maven Wrapper (3.9.9) |
| Security | Spring Security, JJWT 0.12.6, BCrypt |
| Data | Spring Data JPA / Hibernate, PostgreSQL (prod) / H2 (`dev` & `test`) |
| Frontend | React 19, React Router 7, Axios, Vite 8 |

## Architecture

```mermaid
flowchart TB
    subgraph Frontend
        React[React + Vite]
    end
    subgraph Backend
        Controller[Controllers]
        Service[Services]
        Repository[Repositories]
        Controller --> Service --> Repository
    end
    DB[(PostgreSQL / H2)]
    React -->|REST / JWT| Controller
    Repository --> DB
```

## Project Structure

```text
Gig_Project/
├── backend/          # Spring Boot API
├── frontend/         # React + Vite UI
├── .gitattributes
├── .gitignore
└── README.md
```

## Prerequisites

- **Java 21** (JDK 21)
- **Node.js 18+** & npm
- **PostgreSQL 14+** *(optional — not required if running with the `dev` H2 profile)*

## Quick Start (After Cloning)

### 1. Backend

> Note: Maven Wrapper (`mvnw` / `mvnw.cmd`) is included, so Maven does not need to be installed globally. If `JAVA_HOME` is not set, point it to your JDK 21 installation before running.

#### Option A — Zero-Setup Local Mode (Embedded H2 + Demo Seed Data)

- **Windows (PowerShell):**
  ```powershell
  cd backend
  $env:SPRING_PROFILES_ACTIVE = "dev"
  .\mvnw.cmd spring-boot:run
  ```
- **macOS / Linux:**
  ```bash
  cd backend
  SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
  ```

#### Option B — PostgreSQL Mode

1. Create the database:
   ```sql
   CREATE DATABASE gig_platform;
   ```
2. Export environment variables from `backend/.env.example` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`) if different from defaults (`localhost:5432/gig_platform`, `postgres`/`postgres`).
3. Run:
   ```bash
   cd backend
   ./mvnw spring-boot:run   # Windows: .\mvnw.cmd spring-boot:run
   ```

Backend runs at `http://localhost:8080` (`GET /api/health` returns `{"status":"UP","service":"gig-platform"}`).

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

UI runs at `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080`.

## Testing & Verification

- **Backend tests** (uses in-memory H2 `test` profile):
  ```bash
  cd backend
  ./mvnw test              # Windows: .\mvnw.cmd test
  ```
- **Frontend lint & build:**
  ```bash
  cd frontend
  npm run lint
  npm run build
  ```

## Sample Demo Credentials

With demo seeding enabled (default; disable via `SEED_DEMO_DATA=false`), these accounts are seeded automatically on startup:

| Role | Email | Password |
|------|-------|----------|
| Worker | `ramesh.worker@gigconnect.app` | `Password1` |
| Worker | `priya.worker@gigconnect.app` | `Password1` |
| Worker | `suresh.worker@gigconnect.app` | `Password1` |
| Work Giver | `spice.giver@gigconnect.app` | `Password1` |
| Work Giver | `events.giver@gigconnect.app` | `Password1` |
