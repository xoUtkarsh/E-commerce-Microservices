# Secure customer identity migration

The cart and order controllers no longer accept `X-User-ID` from clients.

## Trust boundary
- An access token is validated independently by Order Service and User Service.
- Order Service forwards the caller's bearer token to the authenticated `GET /api/users/me` endpoint.
- User Service derives the trusted subject from its validated JWT and looks up the user's `keyCloakId` in MongoDB.
- User Service returns the internal MongoDB profile ID, which continues to be used to partition cart and order data.
- Only GET `/api/users/me` and POST `/api/users` are currently exposed by the new User Service controller. Legacy administrative user-list/get/update routes have deliberately been removed, rather than left accessible without fine-grained authorization.
- A direct request to Order Service without an authenticated JWT is denied by its Resource Server security filter.

## Required configuration
- Configure `OAUTH2_ISSUER_URI` identically for the gateway, Order Service, and User Service; the configured issuer must exactly match the JWT's `iss` claim. The identity provider must publish its signing keys through the standard discovery/JWKS endpoint.
- This branch retains the current Keycloak subject-to-profile mapping. If migrating away from Keycloak, migrate `keyCloakId` to a neutral stable `identitySubject` field with a data migration and switch to the new issuer.
- Existing users must have `keyCloakId` populated with their actual JWT subject; an unlinked account cannot access cart/order endpoints.
- The gateway still has a separate issuer configured in `configserver/src/main/resources/config/gateway-service.yml`. Align it with `OAUTH2_ISSUER_URI` before deploying.
- Clients send an `Authorization: Bearer <access_token>` header, not `X-User-ID`.

## Remaining release blockers
- **Not production complete:** Add explicit `aud` validation and restrict accepted clients/scopes in each resource server. The token must be intended for this API, not merely signed by the configured issuer.
- Current public registration creates users through Keycloak; fix the registration integration, enforce abuse controls and validation, and securely configure administration credentials before enabling open signup in production.
- Add an operational index/uniqueness strategy for the external identity subject and migrate/resolve any duplicate records.
- Authenticate service-to-service communications that do not carry an end-user token; isolate service networks and protect management endpoints.
- Secure product endpoints in Product Service; gateway-level checks alone are not sufficient.
- Checkout price, inventory concurrency, idempotency, reliable Kafka events, database migrations and full integration tests are outside the scope of this identity fix.
- Add integration tests with a real token issuer/keys or test JWT decoder, including invalid signatures, wrong issuer, unauthorized users, and direct-to-service access.

## Verification
Static review and unit-test sources only; automated compilation, unit tests and integration tests have not been executed here. Do not merge/deploy without running them.
