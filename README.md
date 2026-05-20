# 📦 GateZy — Campus Delivery & Student Logistics Platform

A production-grade campus delivery platform enabling students to order food, stationery, and request product pickups — with real-time tracking, vendor dashboards, and delivery partner management.

## 🏗️ Architecture

**Modular Monolith** — designed for future microservice extraction.

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Frontend   │────▶│   Backend    │────▶│  PostgreSQL  │
│  React + TS  │     │ Spring Boot  │     │    15.x      │
│    (Vite)    │     │   3.4.x      │     └─────────────┘
└─────────────┘     │              │     ┌─────────────┐
                    │              │────▶│    Redis      │
                    │              │     │    7.x        │
                    └─────────────┘     └─────────────┘
```

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React 18, TypeScript, Vite, Tailwind CSS 3 |
| State | Zustand (client), TanStack Query v5 (server) |
| Backend | Java 17, Spring Boot 3.4, Spring Security |
| Database | PostgreSQL 15, Flyway migrations |
| Cache | Redis 7 |
| Auth | JWT (jjwt 0.12.6) with refresh token rotation |
| Realtime | WebSocket (STOMP) |
| Payments | Razorpay (Phase 3) |
| Maps | Google Maps JS SDK (Phase 3) |
| DevOps | Docker, Docker Compose |
| Deploy | Render (backend), Vercel (frontend) |

## 📋 Prerequisites

- **Java 17** (JDK)
- **Node.js 20+** and npm
- **Docker** and **Docker Compose**
- **Git**

## 🚀 Quick Start

### 1. Clone and configure environment

```bash
git clone <repository-url>
cd GateZy
cp .env.example .env
# Edit .env with your values (especially DB_PASSWORD, REDIS_PASSWORD, JWT_SECRET)
```

### 2. Start with Docker Compose

```bash
docker-compose up -d --build
```

This starts PostgreSQL, Redis, Backend (port 8080), and Frontend (port 5173).

### 3. Verify

- **Frontend**: http://localhost:5173
- **Backend Health**: http://localhost:8080/api/v1/health
- **API Docs**: http://localhost:8080/swagger-ui.html
- **Actuator**: http://localhost:8080/actuator/health

## 💻 Local Development (without Docker)

### Backend

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=dev'
```

> Requires PostgreSQL and Redis running locally or via Docker.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## 📁 Project Structure

```
GateZy/
├── backend/
│   ├── src/main/java/com/gatezy/
│   │   ├── auth/              → Authentication module
│   │   ├── users/             → User management
│   │   ├── university/        → University module
│   │   ├── common/            → Shared infrastructure
│   │   ├── config/            → Spring configurations
│   │   └── health/            → Health check endpoint
│   ├── src/main/resources/
│   │   ├── db/migration/      → Flyway SQL migrations
│   │   └── application.yml    → Application configuration
│   ├── build.gradle
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── app/               → Providers, routes, layouts
│   │   ├── modules/           → Feature modules
│   │   ├── components/        → Shared UI components
│   │   ├── services/          → API client, auth service
│   │   ├── store/             → Zustand stores
│   │   ├── hooks/             → Custom React hooks
│   │   ├── types/             → TypeScript interfaces
│   │   └── utils/             → Utility functions
│   ├── vercel.json
│   └── Dockerfile
├── docker-compose.yml
├── Makefile
├── .env.example
└── README.md
```

## 🔧 Available Make Targets

| Command | Description |
|---|---|
| `make up` | Start all services |
| `make down` | Stop all services |
| `make down-v` | Stop and remove volumes |
| `make logs` | Follow all logs |
| `make backend` | Run backend locally |
| `make frontend` | Run frontend locally |
| `make test-backend` | Run backend tests |
| `make test-frontend` | Lint and build frontend |
| `make db-shell` | Open PostgreSQL CLI |
| `make redis-shell` | Open Redis CLI |
| `make help` | Show all targets |

## 🔐 User Roles

| Role | Access |
|---|---|
| `STUDENT` | Browse, order, track deliveries |
| `VENDOR` | Manage menu, process orders |
| `DELIVERY_PARTNER` | Accept & deliver orders |
| `ADMIN` | Full platform management |

## 📖 API Documentation

Once the backend is running, access interactive API docs at:
**http://localhost:8080/swagger-ui.html**

## 📄 License

Private — All rights reserved.
