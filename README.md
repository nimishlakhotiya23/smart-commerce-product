# Catalog Service (Phase 6, Step A)

Standalone Spring Boot 4.1.1 service owning its `products` and `categories` tables in `smart_commerce_catalog`. The monolith is not present in this workspace, so no monolith files or database were changed. The request/response model here is an initial catalog contract and should be reconciled with the monolith before integration.

## Local startup

Requires Java 17, Maven (or `mvnw.cmd`), MySQL on port 3306, a database named `smart_commerce_catalog`, and an account with schema DDL rights. Create the database if needed, then set the password in the current PowerShell session (do not commit it):

```powershell
$env:DB_PASSWORD = '<your-local-mysql-password>'
.\mvnw.cmd spring-boot:run
```

Optional settings: `SERVER_ADDRESS` defaults to `127.0.0.1`; set it only if the service must bind to another interface. `SPRING_DATASOURCE_URL` and `SPRING_DATASOURCE_USERNAME` can override the local defaults. Hibernate `ddl-auto=update` is convenient for this learning service; use managed migrations before production.

## Tests

`ProductApplicationTests.contextLoads` starts the real application context and therefore requires the same local MySQL database and credentials as the service. Run it from the PowerShell session where `DB_PASSWORD` is set:

```powershell
$env:DB_PASSWORD = '<your-local-mysql-password>'
.\mvnw.cmd test
```

The current test is an integration smoke test, not a database-free unit test. If the environment variable is missing, Spring cannot establish the configured JDBC connection and Hibernate cannot read JDBC metadata to initialize its dialect. The test does not supply a password of its own or substitute an embedded database.

No Spring Security dependency or authentication is configured in this starter. Loopback binding is a local development boundary, not authentication. Do not expose the service on a shared network or deploy it until service authentication and authorization are designed. Keep database credentials in environment-specific configuration.

## HTTP API

All endpoints use JSON. Category names and product SKUs are unique case-insensitively. Products require an existing category, and a category assigned to products cannot be deleted.

```http
POST http://localhost:8082/api/categories
Content-Type: application/json

{"name":"Books","description":"Printed books"}
```

Expected: `201 Created`, e.g. `{"id":1,"name":"Books","description":"Printed books"}`.

```http
POST http://localhost:8082/api/products
Content-Type: application/json

{"name":"Distributed Systems","description":"A catalog item","price":29.99,"sku":"BOOK-001","categoryId":1}
```

Expected: `201 Created`, with product fields and `categoryId`/`categoryName` in the response. No entity is serialized directly, avoiding circular JSON and lazy-load exposure.

Endpoints: `GET /api/categories`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}`; equivalent CRUD paths under `/api/products`. Create returns `201`, deletes return `204`, missing resources return `404`, invalid input/unknown product category return `400`, and duplicate names/SKUs or deleting an in-use category return `409`. Errors follow `{timestamp,status,error,message,path,validationErrors}`.

## Current scope

Catalog APIs and persistence only. No REST caller, Kafka, gateway, authentication, pagination, or catalog seed data is included. This workspace did not contain the monolith implementation or Docker Compose, so compatibility with monolith field names/business rules must be confirmed before Step B. Hibernate creates/updates tables automatically; no manual seed step is required.
