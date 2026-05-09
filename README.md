# TutorSchedule

Online appointment scheduling system for K-12 tutoring.

CMPE 172 final project — Vincent Nguyen, San Jose State University, Spring 2026.

## Tech Stack

- Java 17 / Spring Boot 3.2
- SQLite via JDBC (no ORM)
- Thymeleaf templates
- Hand-written SQL

## Build & Run

```bash
mvn spring-boot:run
```

The app starts on port 8080 and creates `tutorschedule.db` in the project root.

Open http://localhost:8080 in a browser.

## Endpoints

| Endpoint                    | Description                   |
| --------------------------- | ----------------------------- |
| `GET /`                     | Home page                     |
| `GET /appointments`         | View available tutoring slots |
| `POST /appointments/book`   | Book a slot                   |
| `POST /appointments/cancel` | Cancel a booking              |
| `GET /health`               | Database health check         |
| `GET /metrics`              | Booking counters (JSON)       |

## Concurrency Test

```bash
mvn test -Dtest=ConcurrencyTest
```

Two threads race to book the same slot — exactly one succeeds.

A bash version is also available for live demos:

```bash
bash scripts/concurrency_demo.sh
```
