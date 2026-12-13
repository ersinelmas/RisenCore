# RisenCore 🚀

**RisenCore: Zero-Dependency, Privacy-First Digital Life & Productivity Hub**

RisenCore is a full-stack web application built with **Java 17 (Spring Boot 3)**, **PostgreSQL 15**, and **React (Vite)**. It is designed for friction-free, low-risk public portfolio hosting with **zero external third-party API dependencies**, **zero PII registration**, **isolated one-click demo sessions**, **in-memory rate limiting**, and **per-user resource quotas**.

---

### ✨ Key Features

- **Zero-PII Hybrid Access:**
  - **1-Click Isolated Demo (`POST /api/auth/demo`):** Provisions an isolated temporary demo account pre-loaded with 14 days of synthetic tasks, habits, budget entries, and wellness logs (`24h` TTL).
  - **Alias-Only Sandbox Accounts (`POST /api/auth/register`):** No name or email collected — only an alias and password. Automatically cleaned up after `14 days` of inactivity.
- **Self-Service Data Portability & Deletion:** Users can export all their data as JSON (`GET /api/v1/users/me/export`) or permanently delete their account immediately (`DELETE /api/v1/users/me`).
- **Local Weekly Insights Engine:** Computes a `0–100` weekly score, task completion rates, habit streaks, week-over-week budget deltas, wellness averages, and localized rule-based highlights completely on-server without external AI calls.
- **Task, Habit, Budget & Wellness Tracking:** Non-medical wellness tracking (`WATER`, `SLEEP`, `EXERCISE`, `STEPS`), habit completion streaks, expense category charts, and task CRUD.
- **Abuse & DoS Hardening:** Pure-Java IP rate limiting (`RateLimitingFilter`), per-user record quotas, global demo/sandbox account caps, scheduled cleanup (`@Scheduled`), and non-root Docker images.
- **Database Migrations & Localization:** Flyway-managed PostgreSQL schema and bilingual (`EN` / `TR`) React UI.

---

### 🛠️ Tech Stack

**Backend:**
- **Java 17** & **Spring Boot 3** (Web, Security, Validation, Data JPA, Scheduling)
- **PostgreSQL 15** & **Flyway**
- **JJWT** (Stateless JWT Auth) & **MapStruct**
- **Springdoc OpenAPI** (disabled in `prod` by default via `SWAGGER_ENABLED=false`)

**Frontend:**
- **React 19** & **Vite 7**
- **Axios**, **React Router**, **ECharts**, **i18next**, **React Hot Toast**

**Deployment (Zero-Cost Stack):**
- **Frontend:** Cloudflare Pages (`frontend/dist`, `_redirects`, `_headers`)
- **Backend + DB:** OCI Always Free VM + `docker-compose.oci.yml` (Caddy auto-HTTPS + memory-tuned Spring Boot & PostgreSQL 15)

---

### 🚀 Getting Started

**1. Configure Environment:**
Copy `.env.example` to `.env` and fill in secure values (`DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, `API_DOMAIN`).

**2. Local Development with Docker Compose:**
```sh
docker-compose up --build
```
- **Frontend:** [http://localhost:5173](http://localhost:5173)
- **Backend API:** `http://localhost:8080`
- **Health Check:** [http://localhost:8080/api/health](http://localhost:8080/api/health)

**3. OCI Production Deployment:**
```sh
docker compose -f docker-compose.oci.yml up -d --build
```

---

### 📄 License

This project is licensed under the **Apache License 2.0**. See the `LICENSE` file for details.

Copyright 2025, Ersin Elmas.
