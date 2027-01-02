# C4 System Context — SportHub

High-level overview of **SportHub** showing the user roles, our 6 microservices, and the external systems they talk to.

## System Context Diagram

```mermaid
flowchart LR
    subgraph Users["Users"]
        Manager["Facility Manager\n(Manages venues, hours & slots)"]
        Student["Student\n(Books slots, pays, joins activities)"]
        Trainer["Trainer\n(Books courts & creates activities)"]
    end

    subgraph Platform["SportHub (Microservices)"]
        Facilities["facilities :8081\n(Luka)\nVenues, spaces & time slots"]
        Reservations["reservations :8082\n(Luka)\nHolds & bookings"]
        Payments["payments :8083\n(Rok)\nCheckout, idempotency & webhooks"]
        Notifications["notifications :8084\n(Rok)\nSubscriptions, inbox & alerts"]
        UsersSvc["users :8085\n(Kristjan)\nProfiles, roles & contact prefs"]
        Activities["sessions (formerly activities) :8086\n(Kristjan)\nTrainer activities & applications"]
        MQ(("RabbitMQ\nEvent Bus"))
    end

    subgraph External["External Systems"]
        Keycloak["Keycloak (OIDC)\nLogin & JWT roles"]
        PayProvider["Simulated Payment Provider\nCheckout & webhooks"]
        SMTP["Email Delivery (Mocked)\nquarkus-mailer mock mode"]
    end

    %% User interactions
    Manager -->|Manage facilities & slots| Facilities
    Student -->|Browse slots| Facilities
    Student -->|Reserve / cancel| Reservations
    Student -->|Pay for HOLD| Payments
    Student -->|Apply / withdraw| Activities
    Student -->|Subscriptions & inbox| Notifications
    Trainer -->|Reserve court opt.| Reservations
    Trainer -->|Create & manage activities| Activities

    %% Synchronous REST calls
    Reservations -->|Check slot & price| Facilities
    Payments -->|Verify HOLD & amount| Reservations
    Activities -->|Verify booking opt.| Reservations
    Notifications -->|Get email & channel prefs| UsersSvc

    %% External integrations
    Users -.->|OIDC Login / JWT| Keycloak
    Payments <-->|Checkout & Webhook| PayProvider
    Notifications -->|Mocked email dispatch| SMTP

    %% Asynchronous events via RabbitMQ
    Facilities -.->|NewSlotsAvailable| MQ
    Payments -.->|PaymentSucceeded / PaymentFailed| MQ
    Reservations -.->|BookingConfirmed / SlotFreed| MQ
    Activities -.->|ActivityPublished / SpotFreed / Cancelled| MQ

    MQ -.->|Confirm / release HOLD| Reservations
    MQ -.->|Cancel linked activity| Activities
    MQ -.->|Receipts & alerts| Notifications
```

## Explanation

- **REST calls (solid arrows):** Used when a service needs an answer right away:
  - `reservations → facilities`: check if a slot is free and get its price.
  - `payments → reservations`: check that the `HOLD` is still valid and get the amount to charge.
  - `sessions → reservations`: check that a Trainer owns the court booking when linking an activity to a facility.
  - `notifications → users`: get the user's email and whether they want email/in-app alerts.
- **RabbitMQ events (dashed arrows):** Used so services don't have to wait on each other:
  - `payments` sends `PaymentSucceeded` / `PaymentFailed` → `reservations` confirms or releases the `HOLD`, and `notifications` sends a receipt.
  - `reservations` sends `BookingConfirmed` / `SlotFreed` → `notifications` alerts watchers, and `sessions` cancels linked activities if the court booking was cancelled.
  - `facilities` (`NewSlotsAvailable`) and `sessions` (`ActivityPublished`, `SpotFreed`, `Cancelled`) → `notifications` alerts subscribed users.
- **External systems:** **Keycloak** handles login and JWT roles, the **Simulated Payment Provider** handles checkout and sends webhooks back to `payments`, and **Email Delivery** is intentionally mocked via `quarkus-mailer` (`quarkus.mailer.mock=true`) rather than wired to a live SMTP/Mailpit server (re-enabling real SMTP only requires runtime `QUARKUS_MAILER_*` env vars).

## Summary

| Type | Name | What it does |
| :--- | :--- | :--- |
| **User** | Facility Manager | Manages venues, courts/halls, opening hours, prices, and publishes free slots. |
| **User** | Student | Browses slots and activities, reserves and pays, cancels bookings, joins activities, and subscribes to alerts. |
| **User** | Trainer | Creates activities for up to `N` students (either with a booked court or outdoors). |
| **Service** | `facilities`, `reservations`, `payments`, `notifications`, `users`, `sessions` *(was `activities`)* | Six independent microservices, each with its own repo and PostgreSQL database. |
| **External** | Keycloak (OIDC) | Login, JWT tokens, and roles (`STUDENT`, `TRAINER`, `MANAGER`). |
| **External** | Simulated Payment Provider | External checkout and webhook simulator used by `payments`. |
| **External** | Email Delivery (Mocked) | Conceptual `EMAIL` channel handled by `quarkus-mailer` in mock mode; real SMTP omitted for scope and re-enabled via env vars. |
