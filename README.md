# SportHub — Notifications Service

This is the **notifications** microservice for **SportHub**, our web app for booking sports courts/facilities and signing up for trainer-led activities.

## What this service does

- Manages user alert subscriptions (`SLOT`, `FACILITY`, `SPORT`, `TRAINER`, `ACTIVITY`, `ACTIVITY_SLOT`).
- Consumes RabbitMQ payment events (`PaymentSucceeded`, `PaymentFailed`) from queue `notifications.payments`, bound to the `sporthub.events` topic exchange with routing key `payment.*`. *(Additional consumers for `BookingConfirmed`, `NewSlotsAvailable`, `SlotFreed`, `ActivityPublished`, `ActivitySlotsPublished`, `SpotFreed`, `ActivitySlotChanged`, and `ActivitySlotCancelled` are planned once event schemas are finalized.)*
- Calls the `users` service (`GET /v1/users/{id}/contact`) via MicroProfile REST Client to resolve email and notification channel settings, falling back gracefully if `users` is unreachable (in-app notifications still save).
- Stores subscriptions and notifications in its own PostgreSQL database (`notifications`) using Quarkus Panache and Liquibase migrations (`001-create-subscriptions.sql`, `002-create-notifications.sql`, run automatically on startup).
- Records email notifications via `quarkus-mailer` in **mock mode** (`quarkus.mailer.mock=true`, no external SMTP server required; see [Email Delivery (Mocked by Design)](#email-delivery-mocked-by-design)).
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
- **Docker** (for Dev Services PostgreSQL/RabbitMQ and container builds)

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
- RabbitMQ broker host/port/credentials (`RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`)

## Email Delivery (Mocked by Design)

### Why actual SMTP mailing is omitted
Real SMTP delivery (and running a local SMTP catcher such as Mailpit) is intentionally kept out of scope for this project:
- Setting up an external SMTP provider requires credentials, TLS/SPF/DKIM configuration, and sender domain verification; even a local Mailpit container adds extra infrastructure without changing the microservice architecture or event-driven contract.
- Keeping `quarkus.mailer.mock=true` preserves the full multi-channel domain model (`NotificationChannel.EMAIL`), user preference checks (`emailNotificationsEnabled` from `users`), and PostgreSQL audit trail (`notifications` table) while keeping local Docker Compose and cloud deployments lightweight.

### How to bring real SMTP delivery back
Because `PaymentEventConsumer` already uses Quarkus's standard `Mailer` API, enabling real SMTP requires **no code changes or image rebuilds**:
1. Provision an SMTP server (e.g., `axllent/mailpit` locally on port `1025`, or a managed provider such as SendGrid, Postmark, or AWS SES in production).
2. Override the runtime environment variables on the `notifications` container:
   - `QUARKUS_MAILER_MOCK=false`
   - `QUARKUS_MAILER_HOST=<smtp-host>`
   - `QUARKUS_MAILER_PORT=<smtp-port>`
   - *(For authenticated/TLS providers, also set `QUARKUS_MAILER_USERNAME`, `QUARKUS_MAILER_PASSWORD`, and `QUARKUS_MAILER_START_TLS=REQUIRED`.)*
3. *(Optional)* Add a scheduled retry job to re-attempt persisted `NotificationStatus.FAILED` email records.
