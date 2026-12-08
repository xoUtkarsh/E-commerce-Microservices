# Full-stack hardening progress

**Important: this branch is a development preview and is NOT production ready.**

## Delivered

- Colorful React 19/Vite storefront with responsive layouts, search, filters, favorites, cart integration, account pages, and authenticated order-history view.
- `/products` accessible for public read; write operations require `ADMIN` at gateway and Product Service.
- Order/User services independently validate JWTs, and `/api/users/me` binds to the verified token subject (inherited from draft PR #2).
- Cart uses actual catalog unit prices and validates input, stock and combined quantities; totals include quantity.
- Order listing endpoint is user scoped, and checkout is **disabled by default** to prevent unsafe order creation.
- Keycloak service registration payload and token endpoint corrected; confidential service-account auth; best-effort compensation when MongoDB save fails.
- Registration disabled by default until abuse controls/identity hardening are complete.
- Config Server directory portable; sample Docker passwords removed in favor of required .env inputs; loopback-local infra ports; MongoDB + Redis added to Compose.
- Spring request validation, narrower management endpoints, safer gateway retry/rate-limit defaults, local CORS whitelist, and basic unit tests/CI workflow.

## Release blockers

1. **Checkout**: implement atomic stock reservation/decrement with concurrency and rollback/compensation, fresh repricing, tamper-resistant orders, idempotency keys, and a durable transactional outbox. Do **not** enable `ecommerce.checkout.enabled` until these pass concurrency, broker-failure and recovery tests.
2. **Authentication**: existing deployment still uses Keycloak. To remove it, deploy a real OpenID Connect issuer such as Spring Authorization Server, migrate `keyCloakId` to a provider-neutral stable subject and migrate accounts; do not issue DIY unsigned JWTs.
3. **JWT audience**: enforce `aud` and permitted-client/scope checks inside each resource service, not just issuer/signature.
4. **Registration**: production signup needs bot prevention, email verification, account recovery, abuse throttling and reconciliation after partial identity/database failures.
5. **Payments**: integrate a trusted PSP using hosted checkout and verified, idempotent webhooks; never store card numbers/CVV.
6. **Persistence**: implement Flyway migrations and database constraints for PostgreSQL, MongoDB identity-index migration, auditing, backup/restore; replace `ddl-auto:update` with `validate` in production.
7. **Messaging**: Kafka events need outbox publisher, retries, DLQs and deduplicated consumers.
8. **Deployment**: local `start-dev` Keycloak, plaintext Kafka, unauthenticated Redis, published ports and the Docker Compose setup are NOT suitable for public deployment. Use TLS, firewalls, private network, secrets manager, authenticated brokers and supported database versions.
9. **Verification**: run CI, end-to-end frontend/backend tests, security scanner, DAST, load tests, disaster recovery drill. GitHub CI added but not yet confirmed passing.

## Local setup

```bash
cp .env.example .env
# edit secrets in .env
docker compose up -d
cd frontend
cp .env.example .env
npm install
npm run dev
```

Frontend default port 5173, gateway port 8080, identity provider port 8443. Start Spring services using module-specific Maven wrappers. Configure matching PostgreSQL credentials (DB_USER/DB_PASSWORD) for order/product modules and a password-encoded MONGODB_URI for User Service; MongoDB is now authentication-enabled.

Frontend requires a configured OIDC public client (Authorization Code + PKCE) to sign in. If backend is offline, a clearly labeled sample catalog is shown, and sample checkout never sends real orders.

The setup does not currently create the `product` and `order` databases automatically; provision them first. Existing PostgreSQL volumes require migration when changing database versions/credentials.

## Testing

```bash
cd frontend && npm install && npm run build
cd ../order && ./mvnw test
cd ../product && ./mvnw test
cd ../user && ./mvnw test
```

**Verification status:** Static review and code commits only; no Maven dependency resolution, CI run, integration test or frontend package install has been completed in this working environment.
