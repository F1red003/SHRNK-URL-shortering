# ✂️ SHRNK — URL Shortener with Click Analytics

> A full-stack URL shortening service with built-in click analytics — built with **React**, **Spring Boot**, and **MySQL**.

---

## 📋 Overview

**SHRNK** lets users shorten long URLs into compact, shareable links and track how they perform with detailed click analytics.

| Feature | Description |
|---|---|
| 🔗 **Link Shortening** | Generate short, unique base-62 codes for any URL |
| 📊 **Click Analytics** | Track clicks per day, by country, and by referrer |
| 🔐 **JWT Authentication** | Secure user registration & login with stateless JWT tokens |
| 🩺 **Health Probes** | Kubernetes-ready liveness, readiness & startup probes |
| 🐳 **Dockerised** | Multi-stage Dockerfiles for both frontend and backend |

---

## 🏗️ Architecture

```
┌──────────────┐       ┌──────────────────┐       ┌───────────┐
│   Frontend   │──────▶│     Backend      │──────▶│   MySQL   │
│  React+Vite  │ :3000 │  Spring Boot API │ :8080 │    :3306  │
│  (Nginx)     │       │  (JWT, JPA,      │       │           │
│              │       │   Flyway, Actuator)      │           │
└──────────────┘       └──────────────────┘       └───────────┘
```

### Tech Stack

| Layer | Technology |
|---|---|
| **Frontend** | React 19 · TypeScript · Vite 8 · React Router · TanStack Query · Recharts · Lucide Icons |
| **Backend** | Spring Boot 3.5 · Spring Security · Spring Data JPA · Flyway · JJWT · Lombok · Actuator + Prometheus |
| **Database** | MySQL 8 |
| **Containerisation** | Docker · Docker Compose |

---

## ⚡ Quick Start

### Prerequisites

- **Docker** & **Docker Compose** (v2+)
- _Or, for local dev:_ Java 17+, Maven, Node.js 20+, MySQL 8

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/SHRNK.git
cd SHRNK
```

### 2. Configure environment variables

```bash
cp .env.example .env
```

Edit `.env` and set **real** values:

```dotenv
MYSQL_ROOT_PASSWORD=your_strong_root_password
MYSQL_PASSWORD=your_strong_db_password
JWT_SECRET=$(openssl rand -base64 48)   # must be ≥ 32 chars
```

### 3. Launch with Docker Compose

```bash
docker compose up -d --build
```

| Service | URL |
|---|---|
| Frontend | [http://localhost:3000](http://localhost:3000) |
| Backend API | [http://localhost:8080](http://localhost:8080) |
| Health check | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |

### 4. Stop the application

```bash
docker compose down
```

To also delete the database volume:

```bash
docker compose down -v
```

---

## 🛠️ Local Development (without Docker)

### Backend

```bash
cd shrnk

# Make sure MySQL is running on localhost:3306
# Export required environment variables:
export SPRING_DATASOURCE_PASSWORD=your_db_password
export JWT_SECRET=your_jwt_secret_at_least_32_characters

./mvnw spring-boot:run
```

The API starts on **http://localhost:8080**.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The dev server starts on **http://localhost:5173** with a proxy forwarding `/api` requests to the backend at `:8080`.

---

## 📁 Project Structure

```
SHRNK/
├── docker-compose.yml        # Orchestrates all 3 services
├── .env.example              # Template — copy to .env
│
├── shrnk/                    # ☕ Backend (Spring Boot)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/shrnk/backend/
│           │   ├── analytics/      # Click aggregation worker
│           │   ├── config/         # Security, JWT, CORS config
│           │   ├── link/           # URL shortening & redirect
│           │   └── user/           # Registration & authentication
│           └── resources/
│               ├── application.yml
│               └── db/migration/   # Flyway SQL migrations
│
└── frontend/                 # ⚛️ Frontend (React + Vite)
    ├── Dockerfile
    ├── nginx.conf
    ├── package.json
    └── src/
        ├── components/       # Reusable UI components
        ├── lib/              # API client & utilities
        └── routes/           # Page routes (auth, dashboard, stats)
```

---

## 🔑 Environment Variables

| Variable | Required | Description |
|---|---|---|
| `MYSQL_ROOT_PASSWORD` | ✅ | MySQL root password |
| `MYSQL_DATABASE` | — | Database name (default: `shrnk`) |
| `MYSQL_USER` | — | Database user (default: `shrnk`) |
| `MYSQL_PASSWORD` | ✅ | Database user password |
| `SPRING_DATASOURCE_URL` | — | JDBC URL (default: `jdbc:mysql://db:3306/shrnk`) |
| `SPRING_DATASOURCE_USERNAME` | — | DB username (default: `shrnk`) |
| `JWT_SECRET` | ✅ | HMAC signing key (≥ 32 chars) |

---

## 📜 License

This project is part of a DevOps academic project.
