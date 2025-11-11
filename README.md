# DDD + CQRS Demo (Java 21, Spring Boot 3.5.7)

This project is a demonstration of Domain-Driven Design (DDD) and the CQRS pattern implemented with Java 21 and Spring Boot 3.5.7.

Package base: `it.alf.ddd`
# DDD + CQRS Demo (Java 21, Spring Boot 3.5.7)

A concise demonstration of Domain-Driven Design (DDD) and the CQRS (Command Query Responsibility Segregation)
pattern implemented using Java 21 and Spring Boot 3.5.7. The example focuses on a small Order aggregate, a
minimal in-memory command/query dispatch mechanism, and a JPA persistence adapter for demonstration and
integration testing.

Base package: `it.alf.ddd`

Key concepts showcased
- CQRS separation with a simple in-memory `CommandBus` and `QueryBus`.
- Aggregate root `Order` with an example domain event `OrderCreatedEvent`.
- Repository port (`OrderRepository`) with a JPA adapter (`JpaOrderRepository`) backed by H2 for local runs.
- REST controllers that translate HTTP requests into commands/queries and return appropriate responses.
- Unit and integration tests that validate the main flow and persistence behavior.

Contents and high-level structure

```
it.alf.ddd
├── application
│   ├── command       # Commands and command handlers
│   ├── query         # Queries and query handlers
│   └── cqrs          # CommandBus, QueryBus, handler interfaces
├── domain
│   ├── model         # Aggregate roots and value objects (Order, OrderId, ...)
│   ├── event         # Domain events (OrderCreatedEvent)
│   └── repository    # Repository port interfaces
├── infrastructure
│   ├── persistence   # JPA entities (OrderEntity)
│   └── repository    # JPA adapter and Spring Data repository
└── interfaces
		├── rest          # REST controllers and request DTOs
		├── dto           # Response DTOs (OrderDto)
		└── mapper        # Mapping between domain and DTOs
```

How it works (short)
- Clients call REST endpoints under `/api/orders`.
- Controllers create Command/Query objects and send them to `CommandBus`/`QueryBus`.
- Buses dispatch to the handler registered for the concrete command/query type.
- Command handlers modify aggregates and persist them via the `OrderRepository` port.
- Query handlers read from the repository and map aggregates to DTOs.

Example flows

Create order
1. POST /api/orders {"customerName": "Alice", "total": 100.0}
2. Controller -> build CreateOrderCommand -> commandBus.send(cmd)
3. CreateOrderHandler -> create Order aggregate -> repository.save(order)
4. Controller -> return 201 Created with Location header (/api/orders/{id})

Get order
1. GET /api/orders/{id}
2. Controller -> build GetOrderQuery -> queryBus.send(q)
3. GetOrderHandler -> repository.findById(id) -> map to OrderDto
4. Controller -> return 200 OK with OrderDto or 404 Not Found

Domain events
- Aggregates record domain events (e.g., `OrderCreatedEvent`) and expose them via pull-style methods
	so an application-layer publisher can publish them to an external event bus. This demo records events
	but does not publish them to external infrastructure by default.

Running the project

Requirements
- Java 21
- Maven

Build and run tests
```pwsh
mvn clean test
```

Run application (development)
```pwsh
mvn spring-boot:run
# or run the packaged jar
mvn package
java -jar target/ddd-cqrs-demo-0.0.1-SNAPSHOT.jar
```

API examples (PowerShell / curl)

Create an order:
```pwsh
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"customerName":"Alice","total":100.0}' -i
```

Get an order:
```pwsh
curl http://localhost:8080/api/orders/<id> -i
```

Configuration and 12-factor guidance

This project follows common cloud-native and 12-factor practices where applicable:
- Configuration (Factor III): values that vary per environment are supplied via environment variables
	(Spring supports `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`,
	and `server.port` can be defined through `PORT`). Default configuration falls back to H2 in-memory for
	local development.
- Backing services (Factor IV): local development uses H2. In production, provide an external DB
	(Postgres/MySQL) via environment variables.
- Port binding (Factor V): the app binds to the port set by `PORT` (or Spring's `server.port`).
- Logs (Factor VI): rely on stdout/stderr (Spring Boot defaults) so logs can be collected by the platform.

Docker and Procfile

- A multi-stage `Dockerfile` is included to build a production image. The container respects the `PORT`
	environment variable.
- A `Procfile` is present for PaaS platforms that use it (Heroku/Cloud Foundry style):

```
web: java -Dserver.port=$PORT -jar target/ddd-cqrs-demo-0.0.1-SNAPSHOT.jar
```

Production recommendations
- Use a managed secret store for sensitive values when possible (Vault, AWS Secrets Manager, Azure Key Vault).
- Enable `spring-boot-starter-actuator` and configure health/readiness endpoints for Kubernetes probes.
- Consider structured JSON logging for production to ease ingestion into log pipelines.

Testing

- Unit tests cover handlers, mappers and domain behavior (JUnit 5 + Mockito).
- Integration tests bootstrap the Spring context and exercise REST endpoints with an H2 in-memory DB.

Continuous integration

Add a CI pipeline that runs `mvn test` and builds/pushes a Docker image to a registry (GitHub Actions,
Azure Pipelines, or other CI/CD provider).

Contributing and next steps

If you want further assistance I can:
- convert any remaining non-English text across docs or sources;
- add an example `application-production.yml` and Actuator configuration;
- create a GitHub Actions workflow for CI and Docker image publish;
- open a branch and commit these documentation changes and create a pull request.

License

This repository is provided for demonstration purposes. Add a LICENSE file if you want a specific
open-source license.

---

All content in this README is English-only and intended to be a complete, consistent description of the
project without losing implementation or operational details.

1) Configuration (Factor III: Config)
- Runtime-configurable values are exposed via environment variables. Common variables supported include:
  - `SPRING_DATASOURCE_URL` — JDBC URL (fallback: H2 in-memory for local dev)
  - `SPRING_DATASOURCE_USERNAME` — DB username (fallback: `sa`)
  - `SPRING_DATASOURCE_PASSWORD` — DB password (fallback: empty)
  - `SPRING_DATASOURCE_DRIVER` — JDBC driver (fallback: `org.h2.Driver`)
  - `PORT` — HTTP port to bind the server (fallback: `8080`)

2) Backing services (Factor IV)
- Local development uses H2 in-memory. For production, connect an external backing service (Postgres, MySQL) via environment variables.

3) Port binding (Factor V)
- The app binds to the port defined in `PORT` and runs as a single stateless process suitable for containerization or PaaS deployment.

4) Logs (Factor VI)
- Application logs are written to stdout/stderr (Spring Boot defaults), which allows log collectors / aggregators to capture the output.

5) Processes (Factor II)
- The application is designed as a stateless process: persistent state is stored in backing services, not local files.

6) Containerization and Procfile
- A `Dockerfile` (multi-stage) is available in the repository to build a production image. The container respects the `PORT` variable for port binding.
- A `Procfile` is also present for platforms that use it (Heroku/Cloud Foundry style):

```
web: java -Dserver.port=$PORT -jar target/ddd-cqrs-demo-0.0.1-SNAPSHOT.jar
```

Quick examples

Build and run locally:

```pwsh
mvn clean package
mvn spring-boot:run
```

Build and run with Docker:

```pwsh
docker build -t ddd-cqrs-demo:latest .
docker run -e PORT=8080 -p 8080:8080 ddd-cqrs-demo:latest
```

Security and production recommendations

- Use a secret manager (Azure Key Vault, AWS Secrets Manager, HashiCorp Vault) or platform-native secrets instead of environment variables for sensitive data where supported.
- Add `spring-boot-starter-actuator` (present) and configure health/readiness endpoints for Kubernetes probes.
- Consider structured JSON logging for production to facilitate ingestion into log pipelines.

---

## Tests and coverage

Run tests with Maven:

```pwsh
mvn clean test
```

Tests included in this project (high level):
- `it.alf.ddd.application.command.CreateOrderHandlerTest` — unit test for the create-order handler
- `it.alf.ddd.application.cqrs.CommandBusTest` — unit tests for command dispatch
- `it.alf.ddd.application.cqrs.QueryBusTest` — unit tests for query dispatch
- `it.alf.ddd.application.query.GetOrderHandlerTest` — unit test for the get-order handler
- `it.alf.ddd.interfaces.mapper.OrderMapperTest` — unit test for DTO mapping
- `it.alf.ddd.domain.OrderTest` — unit tests for the domain aggregate
- `it.alf.ddd.OrderIntegrationTest` — integration test running the Spring context and exercising endpoints with H2

These tests cover the main CQRS demo flows: dispatch, handler logic, mapping and an integration path with in-memory persistence.

---

If you want, I can also:
- convert all remaining inline Italian comments in source files to English (I scanned and found README as the primary Italian content; I can re-scan and update any remaining occurrences),
- add an `application-production.yml` example,
- add a GitHub Actions workflow for CI (run tests and optionally build/publish Docker image).
