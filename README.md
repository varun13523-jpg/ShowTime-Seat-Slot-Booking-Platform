# 🎬 ShowTime: Concurrency-safe Seat & Slot Booking Platform

Java 17 · Spring Boot 3 · Spring Security (JWT) · JPA/Hibernate · MySQL · React (Vite)

Seats are **held for 10 minutes**, **confirmed only after payment**, and protected by DB row locks
(`SELECT ... FOR UPDATE`), an optimistic `@Version`, and a `UNIQUE(show_id, seat_id)` constraint, so one seat can never be sold twice.

## Run it locally

**Prerequisites:** JDK 17, Maven 3.9+, Node 18+, MySQL 8 (or Docker).

### 1. Database
Option A (Docker): `docker compose up -d`
Option B (local MySQL): make sure it runs on port 3306 with user `root` / password `root`.
(The `showtime` database is created automatically. For other credentials, set env vars `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`.)

### 2. Backend  (terminal 1)
```bash
cd backend
mvn spring-boot:run
```
API: http://localhost:8080 · Swagger UI: http://localhost:8080/swagger-ui.html
On first start demo data is seeded: venue (40 seats) + 2 shows + users:

| Role  | Email               | Password |
|-------|---------------------|----------|
| USER  | user@showtime.com   | user123  |
| ADMIN | admin@showtime.com  | admin123 |

### 3. Frontend  (terminal 2)
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173

### 4. Concurrency test (put the result in your resume/README!)
```bash
cd backend
mvn test
```
Fires 100 threads at one seat and asserts exactly 1 succeeds. (Runs on in-memory H2 in MySQL mode.)

## Demo script
1. Log in as user → open a show → pick seats → **Hold** → see countdown → **Pay**.
2. Open a second browser (incognito) as another user: held seats show yellow and can't be taken.
3. Hold seats and wait 10 min (or set `app.hold-minutes=1`): the scheduler releases them.
4. Log in as admin → `/admin` → stats + create show.

## API
| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Public |
| GET | /api/shows?city=&title=&date=&page= | Public |
| GET | /api/shows/{id}/seats | USER |
| POST | /api/bookings/hold `{showId, showSeatIds[]}` | USER |
| POST | /api/bookings/{id}/pay (header `Idempotency-Key`, body `{success}`) | USER |
| POST | /api/bookings/{id}/cancel | USER |
| GET | /api/bookings/my | USER |
| POST/PUT | /api/admin/shows, /api/admin/shows/{id} | ADMIN |
| GET | /api/admin/stats, /api/admin/venues | ADMIN |

## Deploy (free tiers)
- **Database + Backend: Railway** (or Render). Add a MySQL service, deploy `backend/`, set env vars:
  `DB_HOST DB_PORT DB_NAME DB_USER DB_PASSWORD JWT_SECRET` (32+ random chars) and `CORS_ORIGIN=https://<your-vercel-url>`.
  Build: `mvn -DskipTests package` · Start: `java -jar target/showtime-1.0.0.jar`
- **Frontend: Vercel**. Import repo, root dir `frontend`, framework Vite, env var `VITE_API_URL=https://<backend-url>`.

## Design notes
- Layers: controller → service (`@Transactional`) → repository → MySQL. DTOs only, no entities in responses.
- `hold()` locks rows in id order (avoids deadlocks); expired holds are released by `SeatHoldExpiryJob` every minute.
- `pay()` locks the booking row; a repeated call on a CONFIRMED booking returns the same booking (idempotent).
- JWT is kept in localStorage for simplicity (XSS trade-off; httpOnly cookies are safer).
