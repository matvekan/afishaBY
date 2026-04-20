# Development plan

## Iteration 1 (current)

- [x] Choose architectural baseline (modular monolith + clean boundaries)
- [x] Configure PostgreSQL + Flyway
- [x] Build initial domain model and schema
- [x] Implement session browse endpoint
- [x] Implement seat lock endpoint with concurrency guard

## Iteration 2

- [x] Add authentication (JWT + refresh)
- [x] Add role-based access model (ADMIN, ORGANIZER, USER)
- [x] Add organizer flows: event/session management

## Iteration 3

- [x] Add cart and order creation
- [x] Integrate payment provider stub + webhook
- [x] Generate QR ticket after successful payment

## Iteration 4

- [ ] Unit tests for business services (>40% target on core logic)
- [ ] Integration tests with Testcontainers
- [ ] OpenAPI documentation and deployment guide
