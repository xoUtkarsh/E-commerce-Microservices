# Production-readiness assessment (initial hardening pass)

This is **not yet production-ready**. Fixes in this branch:
- Cart uses actual product price instead of a hard-coded value; combined stock quantities are validated, and invalid/null items rejected.
- Order totals include quantity and database operations in checkout are transactional.
- Config Server uses a portable classpath configuration location.
- Actuator exposure is narrowed at Config Server; Compose requires explicit passwords.

## Release blockers
1. **Authorization:** /cart and /orders trust arbitrary X-User-ID headers. Map the verified JWT subject to an internal user ID; enforce authorization inside each service, especially on direct service connections. Do not deploy with client-selected identity.
2. **Stock reservation:** A cart check does not prevent overselling. Reserve or decrement inventory atomically during checkout and support compensation.
3. **Reliable event publication:** Current StreamBridge.send is not a transactional outbox, and the notification consumer needs idempotency, retries and DLQ handling. Order database transactions cannot atomically commit Kafka publication.
4. **Duplicate checkouts:** Add idempotency keys and concurrency locking.
5. **Fresh pricing:** Refresh current prices during checkout, not just when adding to cart.
6. **Deployment:** Compose omits MongoDB, Kafka, Redis, and identity provider services; production configuration needs environment-specific hostnames, health checks, secrets management and infrastructure.
7. **Database migrations:** Replace Hibernate ddl-auto:update with versioned Flyway/Liquibase migrations and validate production schemas.
8. **Security:** Harden gateway role extraction, endpoint policies, actuator settings on all services, TLS, network policies and CORS.
9. **Testing/CI:** Add unit, integration and end-to-end tests; security scanning, dependency verification and automated deployment checks.
10. **Repository hygiene:** Remove tracked IDE files, application logs and local Loki/MinIO data; scan repository history for sensitive data and rotate previously shared credentials.

## Running Docker Compose
Provide POSTGRES_PASSWORD, PGADMIN_DEFAULT_PASSWORD and RABBITMQ_PASSWORD as environment variables. Align DB_USER / DB_PASSWORD in service configuration with the PostgreSQL credentials. Existing PostgreSQL volumes retain their initialized users/passwords.

## Verification
Static inspection only: Maven dependency resolution, compilation, tests, runtime configuration and external integrations were not executable in this environment. Do not deploy without validating the full stack.
