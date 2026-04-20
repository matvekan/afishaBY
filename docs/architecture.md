# AfishaBY Architecture (Phase 1)

## Architectural style

- Modular monolith based on Clean Architecture principles.
- Project boundaries are split into packages:
  - `web` - REST controllers and transport DTOs.
  - `service` - application services with business use-cases.
  - `domain` - entities and domain enums.
  - `repository` - JPA adapters to persistence.
  - `common` - API wrappers and exception model.

## Current business modules

1. Identity and access model (users, roles).
2. Event catalog (events, venues, halls, sessions).
3. Seat reservation lock (temporary lock with timeout).

## Data model

Initial Flyway migration creates the following core tables:

- `users`, `roles`, `user_roles`
- `venues`, `halls`, `seats`
- `events`, `event_sessions`
- `seat_locks`
- `ticket_orders`, `tickets`

The schema is normalized and includes explicit relations needed for booking flow.

## API v1 (implemented now)

- `GET /api/v1/sessions` - paged catalog of published sessions with filters.
- `POST /api/v1/sessions/{sessionId}/locks` - lock seat for 15 minutes.
- `POST /api/v1/orders/cart` - create cart order from active seat locks.
- `POST /api/v1/orders/{orderId}/checkout` - start payment for cart order.
- `POST /api/v1/payments/webhook` - finalize payment (stub provider callback).
- `GET /api/v1/tickets/my` - get issued tickets with QR payload.

## Security

- Stateless security with Spring Security + JWT access token.
- Refresh tokens are persisted in `refresh_tokens` table and rotated on refresh.
- Implemented URL-based RBAC:
  - `/api/v1/admin/**` -> `ROLE_ADMIN`
  - `/api/v1/organizer/**` -> `ROLE_ORGANIZER` or `ROLE_ADMIN`
- Implemented method-level RBAC on seat lock use-case.
- Auth API:
  - `POST /api/v1/auth/register`
  - `POST /api/v1/auth/login`
  - `POST /api/v1/auth/refresh`
  - `POST /api/v1/auth/logout`
  - `GET /api/v1/auth/me`

## Planned next increments

1. Ticket validation endpoint for entrance scanning.
2. Extended payment flows (retry/refund).
3. Test suite: unit + integration with Testcontainers.
