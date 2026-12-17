# yugo-analytics

Role-aware dashboards and trend data for the Yugo transit platform.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5.2](https://img.shields.io/badge/Spring_Boot-3.5.2-6DB33F?logo=springboot&logoColor=white)
![Spring Cloud OpenFeign](https://img.shields.io/badge/OpenFeign-6DB33F?logo=spring&logoColor=white)
![Eureka](https://img.shields.io/badge/Netflix_Eureka-client-blue)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
[![License: MIT](https://img.shields.io/badge/License-MIT-green)](LICENSE)

[Yugo overview](https://github.com/yugo-org) · [Architecture](https://github.com/yugo-org#architecture) · [Run the platform](https://github.com/yugo-org/yugo-infra)

## What it does

A read-side aggregation service behind [yugo-gateway](https://github.com/yugo-org/yugo-gateway). It has no database of its own: it calls the other services with Feign and combines the results.

```mermaid
flowchart LR
    G[yugo-gateway] --> AN[yugo-analytics :8080]
    AN --> A[yugo-auth]
    AN --> T[yugo-trip]
    AN --> W[yugo-wallet]
    AN --> R[yugo-route]
    AN --> TR[yugo-tracking]
    AN -->|register| E[yugo-eureka]
```

## Features

- One dashboard endpoint whose content depends on the role: admin, organization owner or manager, operator, or passenger
- Time-series for trips, revenue and top-ups (hour, day or week)
- Route list and fleet status with last known GPS position
- A failed upstream call is logged and leaves that section empty instead of failing the request

Some dashboard fields are still placeholders (for example the organization count and per-vehicle breakdown), and totals are computed from limited page sizes.

## Tech stack

Java 21, Spring Boot 3.5.2 (Web, Security), Spring Cloud OpenFeign and Eureka client, springdoc.

## Getting started

Prerequisites: JDK 21, [yugo-commons](https://github.com/yugo-org/yugo-commons) installed (`./mvnw install` in that repo), and the upstream services.

| Variable | Default |
|---|---|
| `AUTH_SERVICE_URL` | `http://yugo-auth:8081` |
| `WALLET_SERVICE_URL` | `http://yugo-wallet:8082` |
| `TRIP_SERVICE_URL` | `http://yugo-trip:8083` |
| `TOKEN_SERVICE_URL` | `http://yugo-token:8084` |
| `ROUTE_SERVICE_URL` | `http://yugo-route:8086` |
| `TRACKING_SERVICE_URL` | `http://yugo-tracking:8087` |
| `EUREKA_HOST` | `yugo-eureka` |
| `EUREKA_USER`, `EUREKA_PASSWORD` | Set to match the Eureka server |

```bash
./mvnw spring-boot:run
```

Runs on port 8080, with Swagger UI at `/swagger-ui.html`. It trusts the `X-User-Id` and `X-User-Role` headers set by the gateway, so do not expose it publicly.

Docker (run from the directory that contains both `yugo-commons` and `yugo-analytics`):

```bash
docker build -f yugo-analytics/Dockerfile -t yugo-analytics .
```

The image exposes port 8080.

## API

| Method | Path | Access |
|---|---|---|
| GET | `/api/v1/analytics/dashboard` | Any signed-in user |
| GET | `/api/v1/analytics/trends?metric=TRIPS\|REVENUE\|TOPUPS&granularity=HOUR\|DAY\|WEEK&from=&to=` | Admin, organization, operator |
| GET | `/api/v1/analytics/routes` | Admin, organization |
| GET | `/api/v1/analytics/fleet` | Admin, organization |

## Project layout

```
src/main/java/com/yugo/analytics/
  config/ security/    auth and Feign setup
  controller/ service/ endpoints and aggregation
  feign/ dto/          upstream clients and models
```

## Part of Yugo

Yugo is a smart public transit platform for Kathmandu: NFC/QR fare payment and live bus tracking. See all repositories at https://github.com/yugo-org.

## License

[MIT](LICENSE)
