# Showly

![Showly home](screenshots/01-city-picker.png)

https://github.com/user-attachments/assets/08efb416-8024-4101-aff5-bd2c2a9424c4

*A walkthrough of the running app: city and date pick, seat map, a booking that races another user, and the confirmation code.*


**Live demo: https://showly-idlk.onrender.com** — free tier, so the first load can take about a minute while the service wakes up.

A movie and live-event ticket booking platform (BookMyShow/District-style), built as a
full-stack portfolio project. Synthetic catalogue only: every movie, event, venue and
artist is fictional.

## Stack

- **Backend:** Java 17, Spring Boot 3, Spring Data JPA, PostgreSQL
- **Frontend:** React 18, TypeScript, Vite, Tailwind CSS, React Router
- **Tests:** 7 backend integration tests (real PostgreSQL) + 9 frontend unit tests (Vitest)

## What it does

- Browse movies and live events by city (Pune / Mumbai / Bengaluru seed data)
- Movie detail with a 5-day date strip, venues, showtimes and live availability
- Interactive seat map with priced categories (Classic / Prime / Recliner)
- General-admission events with ticket tiers and live remaining counts
- 10-minute seat holds with a live countdown; expired holds release automatically
- TestPay simulated checkout (no real charge): `4242 4242 4242 4242` succeeds,
  any card ending `0002` shows a decline
- Booking confirmation with code and demo QR; "My bookings" lookup by email

## The interesting part: seat inventory under concurrency

- Holding a seat runs `SELECT ... FOR UPDATE` on the exact `show_seat` rows inside one
  transaction, so concurrent requests for the same seat serialize and exactly one wins;
  losers get HTTP 409.
- A `unique(showtime_id, seat_id)` constraint plus `booking_seat.unique(show_seat_id)`
  make double-booking impossible even if application logic is bypassed.
- GA tiers are capacity-checked and incremented under a row lock: no oversell.
- Holds expire via a scheduled sweeper (15s) that returns seats/tiers to inventory;
  paying after expiry returns HTTP 410 and releases the hold.
- Payment is idempotent per booking (`payment.booking_id` unique): a retried or double
  payment returns the original result, never a second charge.
- `ConcurrentHoldTest` fires 20 threads at one seat (1 wins, 19 get 409) and 20 threads
  at a 5-capacity tier (5 win, sold == 5, never 6).

## Run it

### With Docker (everything, one command)

```bash
docker compose up --build
# open http://localhost:8080
```

### Locally

```bash
# 1. PostgreSQL 14+ with an empty database
createdb showly

# 2. Backend (seeds the catalogue on first run)
cd backend && mvn spring-boot:run        # Maven 3.9+ on JDK 17 (no wrapper is committed in this repo)

# 3. Frontend dev server (proxies /api to :8080)
cd frontend && npm install && npm run dev   # http://localhost:5173
```

DB connection is configured with `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` /
`DB_PASSWORD` env vars (defaults: localhost:5432/showly, user postgres).

## Tests

```bash
cd backend && mvn test        # needs PostgreSQL database showly_test (createdb showly_test)
cd frontend && npm test
```

## Honest limitations (by design, for a portfolio demo)

- **TestPay is simulated.** No real payment gateway is integrated and no charge is
  possible. The contract (hold -> pay -> confirm, decline path, idempotency) mirrors a
  real provider; swapping in Stripe/Razorpay test mode is the documented next step.
- **No email/SMS.** Confirmations live on the confirmation page and "My bookings";
  nothing is sent.
- **No accounts or auth.** Bookings are keyed by email lookup; there is no login, and the
  email lookup is not authorization - anyone who knows an email can view its bookings.
  Real ticketing needs accounts and signed-in booking ownership.
- **Demo QR is decorative** (deterministic pattern from the booking code), not a
  scannable ticket.
- Hosted on Render's free tier: the service sleeps when idle, so the first request can take about a minute.

## Repo layout

```
backend/    Spring Boot app (entities, repositories, services, controllers, tests)
frontend/   React + TS app (pages, components, lib tests)
screenshots/  Real browser captures of the running app
docker-compose.yml, backend/Dockerfile, frontend/Dockerfile
```
