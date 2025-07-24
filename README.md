
# Yugo Admin Service

The **Yugo Admin Service** is a centralized gateway for administrators to access and manage data from all other microservices within the Yugo Smart Mobility ecosystem. This service acts as a **read-and-control aggregation layer** using Feign clients — no direct DB access is needed.

---

## 📦 Features

- Aggregates data from:
  - ✅ `yugo-auth`: Users, roles, verification
  - ✅ `yugo-wallet`: Wallets, transactions, ledgers
  - ✅ `yugo-trip`: Active and past trips
  - ✅ `yugo-route`: Routes and stops
  - ✅ `yugo-token`: Tap devices, provision tokens, audit logs
- 🔒 Secured with JWT-based authentication and `ADMIN` role validation
- 📄 OpenAPI/Swagger UI support for testing and documentation
- 📁 No internal database — relies 100% on Feign clients to interact with other services

---

## 🗂 Project Structure

```

yugo-admin/
├── config/
│   ├── SwaggerConfig.java
│   ├── FeignErrorDecoderConfig.java
│   └── SecurityConfig.java
├── security/
│   └── JwtAuthFilter.java
├── controller/
│   └── AdminController.java
├── feign/
│   ├── AuthServiceClient.java
│   ├── WalletServiceClient.java
│   ├── TripServiceClient.java
│   ├── TokenServiceClient.java
│   └── RouteServiceClient.java
├── dto/
│   ├── auth/
│   ├── trip/
│   ├── token/
│   └── route/
├── resources/
│   └── application.yml
└── YugoAdminApplication.java

````

---

## ⚙️ Setup Instructions

### ✅ Prerequisites

- Java 17+
- Maven 3.8+
- Docker (for full system testing)

### 🚀 Run Locally

```bash
# Clone the repo
git clone https://github.com/your-org/yugo-admin.git
cd yugo-admin

# Run the service
./mvnw spring-boot:run
````

Or, package it:

```bash
./mvnw clean package
java -jar target/yugo-admin-0.0.1-SNAPSHOT.jar
```

> Default port: `8080`

---

## 📚 API Documentation

* Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
* OpenAPI JSON: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

---

## 🔐 Security & Auth

This service uses JWT validation:

* All endpoints require a valid `Authorization: Bearer <token>` header.
* Only users with `ADMIN` role can access `/api/admin/**` endpoints.
* The token is validated by calling the `/api/auth/validate` endpoint from the `yugo-auth` service.

---

## 🧩 Feign Clients Integration

The service uses OpenFeign to interact with:

* **AuthService** (`yugo-auth`)
* **TripService** (`yugo-trip`)
* **WalletService** (`yugo-wallet`)
* **TokenService** (`yugo-token`)
* **RouteService** (`yugo-route`)

All Feign clients are located in `feign/` directory.

---

## 🔌 Sample Admin Endpoints

| HTTP Method | Endpoint                      | Description                 |
| ----------- | ----------------------------- | --------------------------- |
| `GET`       | `/api/admin/users`            | Get all registered users    |
| `GET`       | `/api/admin/users/{id}`       | Fetch specific user details |
| `GET`       | `/api/admin/wallets`          | View all wallets            |
| `GET`       | `/api/admin/trips`            | Paginated trip data         |
| `GET`       | `/api/admin/routes`           | List all routes             |
| `POST`      | `/api/admin/routes`           | Create new route            |
| `GET`       | `/api/admin/devices`          | View all tap devices        |
| `POST`      | `/api/admin/devices/register` | Register a new tap device   |

> All endpoints are documented in Swagger.

---

## 🛡 Role-Based Access Control

All endpoints are protected with:

```java
@PreAuthorize("hasRole('ADMIN')")
```
The security configuration is handled via `SecurityConfig.java` with `JwtAuthFilter`.
---

## 🔁 Environment Variables

These are set in `application.yml`:

```yaml
server:
  port: 8080

services:
  auth: http://localhost:8081
  wallet: http://localhost:8082
  trip: http://localhost:8083
  token: http://localhost:8084
  route: http://localhost:8086

springdoc:
  swagger-ui:
    path: /swagger-ui.html
    operations-sorter: method
  api-docs:
    path: /api-docs
```

---

## 📦 Docker Support

To include this in your `docker-compose` stack, expose it on port `8080` and configure its service name as `yugo-admin`.

```yaml
yugo-admin:
  build: .
  ports:
    - "8080:8080"
  depends_on:
    - yugo-auth
    - yugo-wallet
    - yugo-trip
    - yugo-token
    - yugo-route
```

---

## 👨‍💻 Developer Notes

* For local testing, ensure other microservices are up.
* Swagger docs auto-update via SpringDoc.
* No database required, so startup is lightweight.

---

## ✨ Future Enhancements

* Admin dashboard frontend
* Downloadable reports (CSV/Excel)
* Activity logs and auditing
* Role/permission editor for power admins

---

## 🧑‍💼 Maintainers

Built and maintained by the Yugo Smart Mobility backend team.

---
