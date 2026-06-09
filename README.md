# Yugo Admin Service

`yugo-admin` is an internal admin aggregation service for the Yugo platform.

It is no longer intended to act as a public gateway or a generic CRUD proxy for other services.

## Purpose

This service should be used for:

- admin dashboard aggregation
- combined stats across multiple services
- future admin reporting endpoints
- cross-service admin views that genuinely need aggregation

This service should not be used for:

- direct public ingress
- generic passthrough CRUD to domain services
- replacing the API gateway

## Deployment Model

- `yugo-gateway` is the only public ingress
- `yugo-admin` stays internal on the Docker network
- the gateway exposes `/api/admin/**` and forwards only the aggregation endpoints to this service
- domain-owned admin operations should go directly to the owning service through gateway routing, not through `yugo-admin`

## Current Public Contract

The intended retained admin endpoints are:

- `GET /api/admin`
- `GET /api/admin/dashboard`

Both are expected to be reached through the gateway and protected with admin role checks.

## Internal Dependencies

`yugo-admin` aggregates data from:

- `yugo-auth`
- `yugo-wallet`
- `yugo-trip`
- `yugo-token`
- `yugo-route`

It calls them directly with Feign clients over the internal network.

## Configuration

Runtime service URLs are configured through environment variables with sensible Docker defaults:

- `AUTH_SERVICE_URL`
- `WALLET_SERVICE_URL`
- `TRIP_SERVICE_URL`
- `TOKEN_SERVICE_URL`
- `ROUTE_SERVICE_URL`

Eureka is also configured for service registration.

## Security Model

`yugo-admin` accepts either:

- gateway-forwarded identity headers: `X-User-Id`, `X-User-Role`
- or a direct bearer token in standalone/debug scenarios

In production, the normal path is:

- client -> gateway -> yugo-admin

The gateway is expected to enforce authentication and `ADMIN` role checks before forwarding requests.
