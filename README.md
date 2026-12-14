# Sports Hub — Notifications Service

This is the **notifications** microservice for **Sports Hub**, our web app for booking sports courts/facilities and signing up for trainer-led activities.

## What this service does

- Manages user alert subscriptions (watching freed slots, facilities, sports/trainers, or full activities).
- Listens to domain events from RabbitMQ (`PaymentSucceeded`, `PaymentFailed`, `BookingConfirmed`, `SlotFreed`, `NewSlotsAvailable`, `ActivityPublished`, `SpotFreed`, `Cancelled`).
- Looks up user email and notification channel settings from the `users` service.
- Stores in-app notifications in its own PostgreSQL database (`notifications_db`) and sends emails via SMTP / Mailpit.

## Team & Services

| Service | Owner | Port | Database | Role |
| :--- | :--- | :--- | :--- | :--- |
| `facilities` | Luka | `:8081` | `facilities_db` | Venues, courts/halls, opening hours, and time slots |
| `reservations` | Luka | `:8082` | `reservations_db` | Slot holds, bookings, and cancellations |
| `payments` | Rok | `:8083` | `payments_db` | Checkout, idempotency, webhooks, and payment events |
| **`notifications`** | **Rok** | **`:8084`** | **`notifications_db`** | **Alert subscriptions, in-app inbox, and emails** |
| `users` | Kristjan | `:8085` | `users_db` | User profiles, roles, and notification settings |
| `activities` | Kristjan | `:8086` | `activities_db` | Trainer activities (max `N` spots) and applications |

## Docs

- [ADR-0001: Architecture & Stack](docs/adr/0001-architecture-and-stack.md)
- [C4 Context Diagram](docs/c4-context.md)

## Requirements

- **Java 25**
- **Maven Wrapper** (`./mvnw`, will be added with the Quarkus project)
- **Node.js / `npx`** (for Spectral and Prism)
- **Docker** (for PostgreSQL, RabbitMQ, Mailpit, and container builds)

## Build, Run & Test

```bash
# Build and run tests
./mvnw verify

# Run locally in dev mode (http://localhost:8084)
./mvnw quarkus:dev

# Lint the OpenAPI spec
npx @stoplight/spectral-cli lint openapi/openapi.yaml

# Run a local mock server on http://127.0.0.1:4010
npx @stoplight/prism-cli mock openapi/openapi.yaml
```
