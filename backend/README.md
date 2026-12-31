# SportsBooking API

Spring Boot 3.4 API for the SportsBooking app. Java 21, MySQL 8, Firebase Authentication, Cloudinary and VNPay sandbox.

## Requirements
- JDK 21
- Docker Desktop (for MySQL)

## Setup
1. Copy the example settings and fill in the real values:
   ```bash
   cp .env.example .env
   ```
2. Put the Firebase admin key at `src/main/resources/firebase-service-account.json`.

Both files are ignored by Git. Never commit them.

## Run
```bash
docker compose up -d mysqldb   # MySQL on port 3307
./mvnw spring-boot:run         # API on http://localhost:8080
```
To run the API in Docker as well: `docker compose up -d --build`.

## Test
```bash
./mvnw test -Dtest='*ServiceTest'
```

## Endpoints
| Path | What it does |
|---|---|
| `/api/v1/auth` | Register, log in, log out, forgot and change password |
| `/api/v1/users/me` | View and update my profile |
| `/api/v1/venues` | Search, view and manage venues |
| `/api/v1/venues/{venueId}/courts` | Courts and their availability |
| `/api/v1/bookings` | Create, list and cancel bookings; owner actions |
| `/api/v1/payments` | Payments |
| `/api/v1/reviews` | Create reviews |
| `/api/v1/venues/{id}/reviews`, `/api/v1/courts/{id}/reviews` | List reviews |
| `/api/v1/notifications` | Device tokens and my notifications |
| `/api/v1/owner/vouchers` | Owner voucher management |
| `/v1/vouchers` | Voucher preview and redeem |
| `/api/v1/upload/image` | Image upload |
| `/api/v1/admin` | Venue approval, user roles, statistics |

Request examples are in `postman_body_examples.json`.
