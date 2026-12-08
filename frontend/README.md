# Chroma — React storefront

A responsive, colorful e-commerce interface built with React, Vite, and Lucide. Designed for the repository's current API Gateway routes.

## Start

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open http://localhost:5173.

## Features

- Responsive storefront, colorful category tiles, searchable/sortable product catalog, wishlist, cart drawer, order history, and account view
- Product catalog loads from `GET /products` on the existing gateway
- When the gateway is offline, a **clearly labeled sample catalog** is shown. Sample-cart checkout is deliberately disabled.
- Login through an **OIDC Authorization Code + PKCE public client**; never put client secrets in frontend environment variables
- Cart calls `GET /cart`, `POST /cart`, `DELETE /cart/items/{id}`
- Checkout calls `POST /orders`; order history requires `GET /orders` in the hardened backend
- All authenticated requests carry the OIDC access token, not a caller-supplied `X-User-ID`

## OIDC setup

Configure `VITE_OIDC_AUTHORITY` and `VITE_OIDC_CLIENT_ID` in `.env`.
For existing Keycloak local development, create a public client supporting Authorization Code + PKCE, allow redirect URI `http://localhost:5173/*` and web origin `http://localhost:5173`, and issue an access token accepted by Gateway/Order/User services. Ensure token audience is `ecommerce-api` when audience validation is enabled.

The OIDC client code is provider-agnostic. Replacing Keycloak with Spring Authorization Server or a managed OIDC provider requires configuring issuer/client and migrating the backend identity subject mapping; this repository is **not** currently migrated off Keycloak.

## API and security notes

- Set `VITE_API_BASE_URL` to the publicly reachable API gateway URL.
- Enable strict CORS at the gateway for the frontend origin only.
- Do not store access tokens in localStorage or log them.
- The demo fallback is not live inventory and is not suitable for real checkout.
- Payments, verified builds, vulnerability reviews, stock reservations, and environment/secret management are required before production launch.

## Production note

This frontend is an integration-ready UI, **not a verified production deployment**. It depends on externally hosted demo images for the sample catalog. The real catalog should use trusted asset URLs and image hosting. For public deployment, prefer a BFF with secure HttpOnly session cookies over exposing OAuth access tokens to JavaScript. Until a BFF exists, the browser OIDC client stores session state in session storage and requires a strong CSP, a carefully reviewed dependency tree, and no XSS vulnerabilities.
