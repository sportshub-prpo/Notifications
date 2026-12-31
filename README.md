# SportHub — Notifications Service

This is the **notifications** microservice for **SportHub**, our web app for booking sports courts/facilities and signing up for trainer-led activities.

## What this service does

- Manages user alert subscriptions (`SLOT`, `FACILITY`, `SPORT`, `TRAINER`, `ACTIVITY`, `ACTIVITY_SLOT`).
- Consumes RabbitMQ payment events (`PaymentSucceeded`, `PaymentFailed`) from queue `notifications.payments`, bound to the `sporthub.events` topic exchange with routing key `payment.*`. *(Additional consumers for `BookingConfirmed`, `NewSlotsAvailable`, `SlotFreed`, `ActivityPublished`, `ActivitySlotsPublished`, `SpotFreed`, `ActivitySlotChanged`, and `ActivitySlotCancelled` are planned once event schemas are finalized.)*
- Calls the `users` service (`GET /v1/users/{id}/contact`) via MicroProfile REST Client to resolve email and notification channel settings, falling back gracefully if `users` is unreachable (in-app notifications still save).
- Stores subscriptions and notifications in its own PostgreSQL database (`notifications`) using Quarkus Panache and Liquibase migrations (`001-create-subscriptions.sql`, `002-create-notifications.sql`, run automatically on startup).
- Sends email notifications via `quarkus-mailer` (mocked in dev/test with `quarkus.mailer.mock=true`; override with Mailpit/SMTP in Docker/K8s).
- Exposes health probes (`/q/health/live`, `/q/health/ready`), Prometheus metrics (`/q/metrics`), and Swagger UI (`/q/swagger-ui`).

## Team & Services

| Service | Owner | Port | Database | Role |
| :--- | :--- | :--- | :--- | :--- |
| `facilities` | Luka | `:8081` | `facilities_db` | Venues, courts/halls, opening hours, and time slots |
| `reservations` | Luka | `:8082` | `reservations_db` | Slot holds, bookings, and cancellations |
| `payments` | Rok | `:8083` | `payments` | Checkout, idempotency, webhooks, and payment events |
| **`notifications`** | **Rok** | **`:8084`** | **`notifications`** | **Alert subscriptions, in-app inbox, and emails** |
| `users` | Kristjan | `:8085` | `users_db` | User profiles, roles, and notification settings |
| `sessions` *(formerly `activities`)* | Kristjan | `:8086` | `activities_db` | Trainer activities (max `N` spots) and applications |

## Docs

- [ADR-0001: Architecture & Stack](docs/adr/0001-architecture-and-stack.md)
- [C4 Context Diagram](docs/c4-context.md)

## Requirements

- **Java 25**
- **Maven Wrapper** (`./mvnw`)
- **Node.js / `npx`** (for Spectral and Prism)
- **Docker** (for Dev Services PostgreSQL/RabbitMQ, Mailpit, and container builds)

## Build, Run & Test

```bash
# Build and run all tests (unit, integration, ArchUnit)
./mvnw verify

# Run locally in dev mode (http://localhost:8084, Dev UI at /q/dev-ui)
# Quarkus Dev Services automatically starts temporary PostgreSQL and RabbitMQ containers if Docker is running
./mvnw -pl notifications-api -am quarkus:dev

# Lint the OpenAPI spec
npx @stoplight/spectral-cli lint openapi/openapi.yaml

# Run a local mock server on http://127.0.0.1:4010
npx @stoplight/prism-cli mock openapi/openapi.yaml
```

## Runtime Configuration (Docker / Kubernetes)

When running outside `quarkus:dev`, configure external dependencies via environment variables (see [k8s/deployment.yaml](k8s/deployment.yaml)):

- `QUARKUS_DATASOURCE_JDBC_URL` (e.g., `jdbc:postgresql://notifications-db:5432/notifications`)
- `QUARKUS_DATASOURCE_USERNAME`
- `QUARKUS_DATASOURCE_PASSWORD`
- `QUARKUS_REST_CLIENT_USERS_API_URL` (defaults to `http://localhost:8085`)
- `QUARKUS_MAILER_HOST` / `QUARKUS_MAILER_PORT` / `QUARKUS_MAILER_MOCK=false` (when using Mailpit or SMTP)
- RabbitMQ broker host/port/credentials (not yet added to `k8s/deployment.yaml`)
