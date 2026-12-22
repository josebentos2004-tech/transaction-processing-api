# Transaction Processing API

A Java/Spring Boot REST API that demonstrates controlled financial transfers, account balance integrity, idempotent requests, and database transaction management.

> Portfolio project focused on backend engineering concepts relevant to financial services and payment platforms. It is an educational demonstration, not a production banking system.

## Key capabilities

- Create and retrieve financial accounts.
- Execute account-to-account transfers.
- Apply debit and credit operations inside one database transaction.
- Prevent overdrafts and reject inactive accounts.
- Enforce matching account and transaction currencies.
- Use pessimistic database locking and deterministic lock ordering for concurrent transfer safety.
- Support idempotency keys to prevent duplicate processing on client retries.
- Secure API endpoints with Spring Security HTTP Basic and role-based access rules.
- Return consistent JSON error responses.
- Expose interactive API documentation through Swagger UI.
- Include automated service tests.

## Technology

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| API | Spring Web / REST |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8 |
| Security | Spring Security |
| Validation | Jakarta Bean Validation |
| Documentation | OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito-compatible Spring test stack, AssertJ |
| Containerization | Docker / Docker Compose |
| Build | Maven |

## Architecture

```text
HTTP Client
    |
    v
REST Controllers
    |
    v
Application Services
    |-- AccountService
    |-- TransferService (@Transactional)
    |
    v
Repositories (Spring Data JPA)
    |
    v
MySQL
```

The transfer service locks both accounts in deterministic account-number order, checks account status and currency, debits the source, credits the destination, and stores the transaction within one transaction boundary.

## Business rules

1. Transfer amount must be greater than zero and support at most two decimal places.
2. Source and destination accounts must be different.
3. Both accounts must exist and be active.
4. Both accounts must use the requested currency.
5. The source account must have sufficient funds.
6. A transfer is atomic: a failure must roll back the debit, credit, and transaction record.
7. Every transfer request must provide an `Idempotency-Key`.
8. Repeating the same request with the same idempotency key returns the original transaction.
9. Reusing an idempotency key with a different payload returns HTTP 409.
10. Monetary values use `BigDecimal`, never floating-point types.

## Run locally

Requirements: Java 21, Maven 3.9+, and MySQL 8.

Create a database and user, or use Docker Compose.

### Start with Docker

```bash
docker compose up --build
```

API: `http://localhost:8080`

Swagger UI: `http://localhost:8080/swagger-ui.html`

The Compose file uses demonstration credentials. Change them before exposing the application outside a local development environment.

### Run with Maven

Set database environment variables:

```bash
export DB_URL='jdbc:mysql://localhost:3306/transaction_db?createDatabaseIfNotExist=true'
export DB_USERNAME='root'
export DB_PASSWORD='your_password'
export APP_DEMO_USERNAME='operator'
export APP_DEMO_PASSWORD='change_this_password'
```

Then:

```bash
mvn clean test
mvn spring-boot:run
```

## Authentication

The demo uses HTTP Basic authentication with an in-memory operator account configured through environment variables.

Default local development username: `operator`

Default local development password: `change_this_password`

Change the password through `APP_DEMO_PASSWORD`. This is a portfolio-friendly demonstration; production deployments should use an identity provider, managed secrets, TLS, account lifecycle controls, and stronger operational security.

## API endpoints

All endpoints are under `/api/v1`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/accounts` | Create an account |
| GET | `/accounts/{accountNumber}` | Retrieve an account |
| POST | `/transactions/transfers` | Transfer funds |
| GET | `/transactions/{reference}` | Retrieve a transaction |

### Create account

```http
POST /api/v1/accounts
Content-Type: application/json
Authorization: Basic ...
```

```json
{
  "ownerName": "Maria João",
  "initialBalance": 50000.00,
  "currency": "AOA"
}
```

Example response:

```json
{
  "id": "generated-uuid",
  "accountNumber": "AO-GENERATED-ACCOUNT-NUMBER",
  "ownerName": "Maria João",
  "balance": 50000.00,
  "currency": "AOA",
  "status": "ACTIVE",
  "createdAt": "2026-01-01T10:00:00Z"
}
```

### Transfer funds

```http
POST /api/v1/transactions/transfers
Authorization: Basic ...
Content-Type: application/json
Idempotency-Key: transfer-client-0001
```

```json
{
  "sourceAccount": "AO-SOURCE-ACCOUNT",
  "destinationAccount": "AO-DESTINATION-ACCOUNT",
  "amount": 15000.00,
  "currency": "AOA"
}
```

A successful transfer returns HTTP `201 Created` and a transaction reference.

### Error examples

- `400 Bad Request`: invalid input, missing idempotency key, same source and destination.
- `401 Unauthorized`: missing or invalid credentials.
- `403 Forbidden`: authenticated user lacks the required role.
- `404 Not Found`: account or transaction does not exist.
- `409 Conflict`: inactive account or idempotency key reused with a different request.
- `422 Unprocessable Entity`: insufficient funds.

## Tests

Run:

```bash
mvn test
```

The test suite covers:
- Successful transfer and balance updates.
- Insufficient funds.
- Idempotent retry.
- Idempotency key reuse with a different payload.

Tests use an in-memory H2 database in MySQL compatibility mode. The runtime database remains MySQL.

## Project structure

```text
src/
├── main/
│   ├── java/ao/josdigital/transactions/
│   │   ├── api/
│   │   ├── config/
│   │   ├── domain/
│   │   ├── dto/
│   │   ├── repository/
│   │   └── service/
│   └── resources/application.yml
└── test/
    ├── java/ao/josdigital/transactions/service/
    └── resources/application-test.yml
```

## Important engineering notes and next steps

This repository is an intermediate portfolio implementation. Before any real banking use, it would require, at minimum:

- A production identity and authorization model with account-level ownership checks.
- A durable idempotency design that safely handles simultaneous requests using the same key, including unique-key collision recovery.
- Integration tests against a real MySQL instance for lock and isolation behavior.
- Database migrations with Flyway or Liquibase instead of schema auto-update.
- Immutable double-entry ledger entries, reconciliation, and auditable reversal workflows.
- Rate limiting, TLS, secrets management, monitoring, alerting, and operational runbooks.
- Currency precision and rounding policies defined per currency and business domain.

The project intentionally does not claim to be a complete Core Banking System.

## Author

**José Bentos**  
Java Backend Developer | Spring Boot | REST APIs

GitHub: `josebentos2004-tech`

---

Built to demonstrate practical backend engineering, financial business rules, and API design.
