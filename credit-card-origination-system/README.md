# Automated Credit Card Origination System

A production-style, backend-only REST API built with **Java 21**, **Spring Boot 3**, **Spring Data JPA**, **PostgreSQL 16**, and **Docker Compose**. The system automates credit card application intake, business-rule eligibility assessment, instant virtual credit card issuance, and secure BCrypt PIN activation.

---

## 1. Project Overview

The Automated Credit Card Origination System replaces manual underwriting queues with an instant, deterministic origination pipeline:

1. Customers submit a credit card application via REST API.
2. Input payloads are validated with Jakarta Bean Validation.
3. Duplicate approved applications for the same `nationalId` are blocked (HTTP `409 Conflict`).
4. Eligibility rules automatically evaluate credit score and annual income.
5. Approved applications are persisted and immediately receive an inactive virtual credit card (`STANDARD` or `PREMIUM`).
6. Rejected applications are persisted with explicit rejection reasons and no card is issued.
7. Customers activate their virtual card by setting a 4-digit PIN, which is hashed with BCrypt before storage.

---

## 2. Main Features

- **Automated Eligibility Engine**: Instant approval/rejection based on credit score and annual income thresholds.
- **Dynamic Tier & Limit Assignment**: Automatic `STANDARD` (`3,000`) and `PREMIUM` (`10,000`) card provisioning.
- **Duplicate Prevention**: Service-layer check plus PostgreSQL unique constraint on `national_id` to prevent concurrent duplicates.
- **Cryptographically Random Card Issuance**: `SecureRandom` 16-digit Luhn-valid card numbers, 3-year expiry dates, and non-persisted 3-digit CVV generation.
- **Secure Card Activation**: 4-digit regex-validated PIN hashed via `BCryptPasswordEncoder`; plain-text PINs and hashes are never logged or returned.
- **Centralized Exception Handling**: Consistent JSON `ApiResponse` envelopes with clean HTTP status codes (`200`, `201`, `400`, `404`, `409`, `500`).
- **Interactive API Docs**: Built-in Swagger / OpenAPI 3 UI.
- **Containerized Deployment**: Multi-stage Java 21 `Dockerfile` and `docker-compose.yml` with PostgreSQL 16 health checks and persistent volumes.

---

## 3. Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.8 |
| Build Tool | Maven |
| Database | PostgreSQL 16 (`postgres:16-alpine`) |
| ORM / Persistence | Hibernate / Spring Data JPA |
| Validation | Jakarta Bean Validation |
| Security & Hashing | Spring Security (`BCryptPasswordEncoder`) |
| API Documentation | Springdoc OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito, Spring MockMvc |
| Containerization | Docker & Docker Compose |

---

## 4. Architecture & Package Structure

Clean layered architecture under base package `com.creditcard.origination`:

```text
credit-card-origination-system/
├── src/
│   ├── main/
│   │   ├── java/com/creditcard/origination/
│   │   │   ├── CreditCardOriginationApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── ApplicationController.java
│   │   │   │   └── VirtualCardController.java
│   │   │   ├── service/
│   │   │   │   ├── ApplicationService.java
│   │   │   │   ├── EligibilityService.java
│   │   │   │   ├── VirtualCardService.java
│   │   │   │   └── CardGeneratorService.java
│   │   │   ├── repository/
│   │   │   │   ├── ApplicationRepository.java
│   │   │   │   └── VirtualCardRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── Application.java
│   │   │   │   └── VirtualCard.java
│   │   │   ├── dto/
│   │   │   │   ├── ApplicationRequest.java
│   │   │   │   ├── ApplicationResponse.java
│   │   │   │   ├── VirtualCardResponse.java
│   │   │   │   ├── CardActivationRequest.java
│   │   │   │   ├── EligibilityResult.java
│   │   │   │   └── ApiResponse.java
│   │   │   ├── enums/
│   │   │   │   ├── ApplicationStatus.java
│   │   │   │   └── CardTier.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── DuplicateApplicationException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── InvalidActivationException.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   └── util/
│   │       └── CardNumberValidator.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/creditcard/origination/
│           ├── service/
│           │   ├── EligibilityServiceTest.java
│           │   ├── ApplicationServiceTest.java
│           │   ├── VirtualCardServiceTest.java
│           │   └── CardGeneratorServiceTest.java
│           └── controller/
│               ├── ApplicationControllerTest.java
│               └── VirtualCardControllerTest.java
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
├── .gitignore
├── pom.xml
└── README.md
```

---

## 5. Database Schema Overview

### `applications` Table
| Column | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` (PK) | Auto-generated identity |
| `applicant_name` | `VARCHAR(150)` | `NOT NULL` |
| `email` | `VARCHAR(150)` | `NOT NULL` |
| `national_id` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` (`uk_applications_national_id`) |
| `annual_income` | `NUMERIC(15,2)` | `NOT NULL` |
| `credit_score` | `INTEGER` | `NOT NULL` |
| `status` | `VARCHAR(20)` | `NOT NULL` (`PENDING`, `APPROVED`, `REJECTED`) |
| `rejection_reason` | `VARCHAR(500)` | Nullable |
| `created_at` | `TIMESTAMP` | `NOT NULL`, auto-populated on insert |

### `virtual_cards` Table
| Column | Type | Constraints |
|---|---|---|
| `id` | `BIGINT` (PK) | Auto-generated identity |
| `application_id` | `BIGINT` (FK) | `NOT NULL`, `UNIQUE` (`applications.id`) |
| `card_number` | `VARCHAR(16)` | `NOT NULL`, `UNIQUE` (stored as String to preserve leading zeros) |
| `expiry_date` | `DATE` | `NOT NULL` (3 years from issuance) |
| `card_tier` | `VARCHAR(20)` | `NOT NULL` (`STANDARD`, `PREMIUM`) |
| `credit_limit` | `NUMERIC(15,2)` | `NOT NULL` |
| `pin_hash` | `VARCHAR(100)` | Nullable until activation; stores BCrypt hash only |
| `is_active` | `BOOLEAN` | `NOT NULL`, defaults to `false` |
| `created_at` | `TIMESTAMP` | `NOT NULL`, auto-populated on insert |

> **Note on CVV**: Per security best practices, CVVs are generated transiently with `SecureRandom` and are **never persisted** in PostgreSQL or logged.

---

## 6. Eligibility Rules

An applicant is **APPROVED** only when both conditions are met:
- `creditScore >= 600`
- `annualIncome >= 20,000`

If either condition fails, the application is saved as **REJECTED** with exact rejection reasons:
- Credit score `< 600`: `Credit score is below the minimum required score of 600.`
- Annual income `< 20,000`: `Annual income is below the minimum required income of 20000.`
- Both fail: Both messages are returned together.

---

## 7. Card Tier & Credit Limit Rules

| Annual Income | Card Tier | Credit Limit |
|---|---|---:|
| Below `80,000` | `STANDARD` | `3,000` |
| `80,000` or above | `PREMIUM` | `10,000` |

Newly issued virtual cards always start inactive (`active: false`).

---

## 8. Service URLs & Ports

| Service | Host Access | Container Port |
|---|---|---|
| **Backend Base URL** | `http://localhost:8092` | `8080` |
| **Swagger UI** | `http://localhost:8092/swagger-ui.html` | `8080` |
| **PostgreSQL Host** | `localhost:5442` | `5432` |
| **Database Name** | `credit_card_db` | — |

---

## 9. API Endpoints & Examples

### 1. Submit Credit Card Application
- **Endpoint**: `POST /api/applications`
- **Request JSON**:
```json
{
  "applicantName": "Rahul Kumar",
  "email": "rahul@example.com",
  "nationalId": "123456789012",
  "annualIncome": 65000,
  "creditScore": 720
}
```
- **Approved Response (`201 Created`)**:
```json
{
  "success": true,
  "message": "Application approved and virtual card generated successfully.",
  "data": {
    "applicationId": 1,
    "applicantName": "Rahul Kumar",
    "status": "APPROVED",
    "card": {
      "cardId": 1,
      "cardNumber": "4532781290345612",
      "cardTier": "STANDARD",
      "creditLimit": 3000,
      "expiryDate": "2029-12-13",
      "active": false
    }
  },
  "timestamp": "2026-12-13T12:00:00"
}
```
- **Rejected Response (`201 Created`)**:
```json
{
  "success": true,
  "message": "Application rejected.",
  "data": {
    "applicationId": 2,
    "applicantName": "Rahul Kumar",
    "status": "REJECTED",
    "rejectionReason": "Credit score is below the minimum required score of 600."
  },
  "timestamp": "2026-12-13T12:00:00"
}
```

### 2. Activate Virtual Card
- **Endpoint**: `POST /api/cards/{cardId}/activate`
- **Request JSON**:
```json
{
  "pin": "1234"
}
```
- **Success Response (`200 OK`)**:
```json
{
  "success": true,
  "message": "Virtual card activated successfully.",
  "data": {
    "cardId": 1,
    "cardNumber": "4532781290345612",
    "cardTier": "STANDARD",
    "creditLimit": 3000,
    "expiryDate": "2029-12-13",
    "active": true
  },
  "timestamp": "2026-12-13T12:05:00"
}
```

---

## 10. Validation & Error Handling

All validation and runtime errors return a standardized error envelope (`success: false`, `data: null`):

| Scenario | HTTP Status |
|---|---:|
| Application submitted (approved or rejected) | `201 Created` |
| Virtual card activated | `200 OK` |
| Bean Validation / invalid PIN / malformed JSON | `400 Bad Request` |
| Virtual card ID not found | `404 Not Found` |
| Duplicate approved `nationalId` or already-active card | `409 Conflict` |
| Unexpected internal error | `500 Internal Server Error` |

Example error response (`409 Conflict`):
```json
{
  "success": false,
  "message": "An approved credit card application already exists for this national ID.",
  "data": null,
  "timestamp": "2026-12-13T12:00:00"
}
```

---

## 11. Security Implementation

- **BCrypt PIN Hashing**: 4-digit PINs are hashed using `BCryptPasswordEncoder` before persistence. Plain-text PINs are never stored or logged, and `pinHash` is never included in any DTO response.
- **Cryptographic Randomness**: Card numbers and transient CVVs use `java.security.SecureRandom`.
- **DTO Isolation**: Entities are never returned directly from controllers; mass-assignment and sensitive field exposure are prevented.
- **Sanitized Errors**: `GlobalExceptionHandler` suppresses SQL statements and stack traces from API responses.
- **Hackathon Access Policy**: `SecurityConfig` configures a stateless REST API (`SessionCreationPolicy.STATELESS`) with CSRF disabled (no browser session cookies are used) and explicitly permits `/api/applications`, `/api/cards/**`, `/swagger-ui.html`, `/swagger-ui/**`, and `/v3/api-docs/**` for Postman and Swagger testing while requiring authentication on any other route.

---

## 12. Unit Testing Instructions

Run all JUnit 5 and Mockito unit/controller tests using Maven from inside `credit-card-origination-system`:

```powershell
mvn test
```

Test suites included:
- `EligibilityServiceTest` — all boundary and tier rules (`599`, `600`, `19999.99`, `20000`, both failing, `79999` STANDARD, `80000` PREMIUM, `125000` PREMIUM)
- `ApplicationServiceTest` — approval + card creation, rejection without card, duplicate `nationalId` conflict, repository persistence assertions
- `VirtualCardServiceTest` — valid PIN activation, invalid PIN rejection, card not found, already active conflict, BCrypt hash verification (never plain text)
- `CardGeneratorServiceTest` — 16-digit Luhn validity, 3-digit CVV format, 3-year expiry
- `ApplicationControllerTest` & `VirtualCardControllerTest` — MockMvc slice tests covering HTTP status codes and JSON payloads

---

## 13. Docker Setup

### Start Application & PostgreSQL
From the `credit-card-origination-system` directory:

```powershell
docker compose up --build
```

Docker Compose starts:
1. `credit-card-postgres` (`postgres:16-alpine` on host port `5442` -> container `5432`) with persistent volume `credit_card_postgres_data`.
2. `credit-card-backend` (Spring Boot on host port `8092` -> container `8080`), waiting for PostgreSQL health check and connecting via `jdbc:postgresql://postgres:5432/credit_card_db`.

### Stop Containers (Preserving Data)
```powershell
docker compose down
```

This stops and removes the containers while keeping the `credit_card_postgres_data` volume intact so all applications and virtual cards persist across restarts.

---

## 14. Local Windows Execution Instructions

If running PostgreSQL in Docker (`5442`) and Spring Boot directly on Windows (`8092`):

1. Start PostgreSQL container (if not already running):
   ```powershell
   docker compose up -d postgres
   ```
2. Set environment variables and start the Spring Boot app in PowerShell:
   ```powershell
   $env:SERVER_PORT="8092"
   $env:DB_URL="jdbc:postgresql://localhost:5442/credit_card_db"
   $env:DB_USERNAME="creditcard_user"
   $env:DB_PASSWORD="creditcard_pass"
   mvn spring-boot:run
   ```

---

## 15. Swagger UI

Once the backend is running, open Swagger UI in your browser:

- **Swagger UI**: `http://localhost:8092/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8092/v3/api-docs`

---

## 16. Postman Testing Instructions

1. **Test Approved Application (`STANDARD` Tier)**:
   - Method: `POST`
   - URL: `http://localhost:8092/api/applications`
   - Header: `Content-Type: application/json`
   - Body:
     ```json
     {
       "applicantName": "Rahul Kumar",
       "email": "rahul@example.com",
       "nationalId": "123456789012",
       "annualIncome": 65000,
       "creditScore": 720
     }
     ```
   - Expect: `201 Created`, `status: "APPROVED"`, `cardTier: "STANDARD"`, `creditLimit: 3000`, `active: false`. Note `cardId`.

2. **Test Duplicate Approved Application**:
   - Re-send the exact same `POST /api/applications` request.
   - Expect: `409 Conflict` with `"An approved credit card application already exists for this national ID."`.

3. **Test Approved Application (`PREMIUM` Tier)**:
   - Method: `POST` -> `http://localhost:8092/api/applications`
   - Body with `"nationalId": "987654321098"`, `"annualIncome": 80000`, `"creditScore": 750`.
   - Expect: `201 Created`, `cardTier: "PREMIUM"`, `creditLimit: 10000`.

4. **Test Rejected Application**:
   - Method: `POST` -> `http://localhost:8092/api/applications`
   - Body with `"nationalId": "555566667777"`, `"annualIncome": 15000`, `"creditScore": 550`.
   - Expect: `201 Created`, `status: "REJECTED"`, both rejection reasons present, no `card` object.

5. **Test Card Activation**:
   - Method: `POST`
   - URL: `http://localhost:8092/api/cards/1/activate`
   - Header: `Content-Type: application/json`
   - Body: `{ "pin": "1234" }`
   - Expect: `200 OK`, `active: true`.

6. **Test Duplicate Activation & Invalid PIN**:
   - Re-send `{ "pin": "1234" }` to `/api/cards/1/activate` -> Expect `409 Conflict`.
   - Send `{ "pin": "12ab" }` -> Expect `400 Bad Request`.
   - Send to `/api/cards/999/activate` -> Expect `404 Not Found`.
