```markdown
# DDD + CQRS Demo (Java 21, Spring Boot 3.5.7)

This project is a demonstration of Domain-Driven Design (DDD) and the CQRS pattern implemented with Java 21 and Spring Boot 3.5.7.

Package base: `it.alf.ddd`

What this demo shows
- A simple CQRS gateway (CommandBus and QueryBus) that dispatches commands/queries to Spring beans acting as handlers.
- A small domain aggregate (`Order`) that records domain events (`OrderCreatedEvent`).
- A repository port (`OrderRepository`) and a JPA adapter `JpaOrderRepository` using Spring Data JPA and an H2 in-memory database for local development.
- REST controllers that send commands/queries through the buses.
- Unit and integration tests demonstrating basic coverage of the main components.

Main features
- Layered structure: `domain`, `application`, `infrastructure`, `interfaces` (API REST)
- Command and Query separation via a minimal in-memory bus implementation
- Aggregate root example: `Order`
- Domain event example: `OrderCreatedEvent`

Project structure (high level)

```
it.alf.ddd
├── application
│   ├── command
│   │   ├── CreateOrderCommand.java
│   │   ├── CreateOrderHandler.java
│   │   └── ...
│   ├── query
│   │   ├── GetOrderQuery.java
│   │   ├── GetOrderHandler.java
│   │   └── ...
│   └── cqrs
│       ├── CommandBus.java
│       ├── QueryBus.java
│       ├── CommandHandler.java
│       └── QueryHandler.java
├── domain
│   ├── model
│   │   ├── Order.java
│   │   ├── OrderId.java
│   │   └── ...
│   ├── event
│   │   └── OrderCreatedEvent.java
│   ├── repository
│   │   └── OrderRepository.java
│   └── service
│       └── DomainService.java (placeholder)
├── infrastructure
│   ├── persistence
│   │   └── OrderEntity.java
│   ├── repository
│   │   ├── SpringDataOrderRepository.java
│   │   └── JpaOrderRepository.java
│   └── config
│       └── (configuration classes)
└── interfaces
    ├── rest
    │   ├── OrderCommandController.java
    │   ├── OrderQueryController.java
    │   └── CreateOrderRequest.java
    ├── dto
    │   └── OrderDto.java
    └── mapper
        └── OrderMapper.java
```

Components and implementation notes

- CommandBus and QueryBus (package `application.cqrs`)
  - These are simple in-memory buses that accept a list of handler beans at startup and map each handler by its command/query type to perform dispatch.
  - Dispatch is performed by looking up the handler registered for `command.getClass()` / `query.getClass()` and invoking `handle(...)`.
  - Note: the current implementation dispatches based on concrete class and does not resolve subtypes or handle complex polymorphism.

- Handlers
  - Handlers implement generic interfaces:
    - `CommandHandler<C,R>` with `R handle(C command)` and `Class<?> commandType()`;
    - `QueryHandler<Q,R>` with `R handle(Q query)` and `Class<?> queryType()`.

- Controllers
  - `OrderCommandController` sends `CreateOrderCommand` to the `CommandBus` and returns `201 Created` with a `Location` header.
  - `OrderQueryController` sends `GetOrderQuery` to the `QueryBus` and returns `200 OK` with `OrderDto` or `404 Not Found`.

CQRS flows — examples

Create order flow

1. Client -> POST /api/orders with JSON body {"customerName":"Alice","total":100.0}
2. `OrderCommandController` builds a `CreateOrderCommand` and calls `commandBus.send(cmd)`.
3. `CommandBus` finds `CreateOrderHandler` and invokes `handle(cmd)`.
4. `CreateOrderHandler` creates the `Order` aggregate and calls `orderRepository.save(order)`.
5. `JpaOrderRepository` converts the aggregate to `OrderEntity` and saves it using `SpringDataOrderRepository` (JPA).
6. Controller returns `201 Created` with `Location: /api/orders/{id}`.

Get order flow

1. Client -> GET /api/orders/{id}
2. `OrderQueryController` builds `GetOrderQuery` and calls `queryBus.send(q)`.
3. `QueryBus` finds `GetOrderHandler` and invokes `handle(q)`.
4. `GetOrderHandler` uses `OrderRepository.findById(orderId)` and maps the aggregate to an `OrderDto` using `OrderMapper`.
5. Controller returns `200 OK` with `OrderDto` or `404 Not Found`.

Domain events
- The aggregate `Order` records domain events (for example `OrderCreatedEvent`) and exposes them via `pullDomainEvents()` so an application-layer publisher could publish them to an external event bus.

Testing

- Unit tests:
  - Handlers and mappers can be unit-tested with Mockito (examples included, e.g. `CreateOrderHandlerTest`).
- Integration tests:
  - `OrderIntegrationTest` uses `@SpringBootTest(webEnvironment = RANDOM_PORT)` and `TestRestTemplate` to exercise REST endpoints with H2 in-memory.

Important files
- `pom.xml` — Maven build and dependencies (Spring Boot BOM used)
- `src/main/resources/application.yml` — datasource, JPA and logging configuration (defaults to H2 for local development)
- `src/main/java/it/alf/ddd/DddCqrsDemoApplication.java` — Spring Boot entry point

API examples (curl / PowerShell)

Create an order:

```pwsh
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"customerName":"Alice","total":100.0}' -i
```

Get an order:

```pwsh
curl http://localhost:8080/api/orders/<id> -i
```

How to build and run

1. Build and run tests:

```pwsh
mvn clean test
```

2. Run the application (development):

```pwsh
mvn spring-boot:run
```

Extensions and suggestions

- Improve handler resolution to support command/query hierarchies or string-based keys.
- Implement an asynchronous CommandBus/QueryBus (CompletableFuture) to better separate write and read models.
- Publish domain events via `ApplicationEventPublisher` or an external bus (Kafka, RabbitMQ) after saving aggregates.

---

## Cloud-native / 12-factor guidance

The project is prepared with cloud-native usage in mind and follows several 12-factor principles. The sections below describe the current configuration and recommended practices.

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

```
Markdown formatted README
```
# DDD + CQRS Demo (Java 21, Spring Boot 3.5.7)

Questo progetto è una demo che mostra l'applicazione di Domain-Driven Design (DDD) e del pattern CQRS usando Java 21 e Spring Boot 3.5.7.

Package base: `it.alf.ddd`

Questa versione include inoltre un semplice gateway CQRS (CommandBus e QueryBus) che dimostra il dispatch dei comandi e delle query verso handler registrati come bean Spring.

Caratteristiche principali
- Separazione in layer: `domain`, `application`, `infrastructure`, `interfaces` (API REST)
- CQRS con gestione separata di Command e Query
- CommandBus e QueryBus semplici, basati su mapping Class -> handler
- Aggregate Root: `Order`
- Eventi di dominio: `OrderCreatedEvent` (registrato dall'aggregate)
- Repository (port) `OrderRepository` e adapter JPA `JpaOrderRepository` con Spring Data JPA + H2 in-memory
- Controller REST che inviano comandi/queries tramite i bus
- Test: JUnit 5 (integration) e Mockito (unit)

Contenuto del README aggiornato
- Documentazione completa dell'architettura e della struttura dei package
- Spiegazione del flusso CQRS (Command -> CommandBus -> CommandHandler -> Repository)
- Dettagli sull'implementazione del `CommandBus` e del `QueryBus`
- Esempi di API (request/response)
- Istruzioni per build, esecuzione e test

Struttura di alto livello

```
it.alf.ddd
├── application
│   ├── command
│   │   ├── CreateOrderCommand.java
│   │   ├── CreateOrderHandler.java
│   │   └── ...
│   ├── query
│   │   ├── GetOrderQuery.java
│   │   ├── GetOrderHandler.java
│   │   └── ...
│   └── cqrs
│       ├── CommandBus.java
│       ├── QueryBus.java
│       ├── CommandHandler.java
│       └── QueryHandler.java
├── domain
│   ├── model
│   │   ├── Order.java
│   │   ├── OrderId.java
│   │   └── ...
│   ├── event
│   │   └── OrderCreatedEvent.java
│   ├── repository
│   │   └── OrderRepository.java
│   └── service
│       └── DomainService.java (placeholder)
├── infrastructure
│   ├── persistence
│   │   └── OrderEntity.java
│   ├── repository
│   │   ├── SpringDataOrderRepository.java
│   │   └── JpaOrderRepository.java
│   └── config
│       └── (config classes)
└── interfaces
		├── rest
		│   ├── OrderCommandController.java
		│   ├── OrderQueryController.java
		│   └── CreateOrderRequest.java
		├── dto
		│   └── OrderDto.java
		└── mapper
				└── OrderMapper.java
```

Componenti e implementazioni principali

- CommandBus e QueryBus (package `application.cqrs`)
	- `CommandBus` e `QueryBus` sono componenti Spring che ricevono una lista di handler (`List<CommandHandler>` / `List<QueryHandler>`) all'avvio. Questa lista è mappata in una `Map<Class<?>, handler>` utilizzata per il dispatch.
	- L'invio avviene tramite `commandBus.send(command)` o `queryBus.send(query)`. Il bus cerca il handler registrato per `command.getClass()` / `query.getClass()` e invoca `handle(...)`.
	- Limitazioni: dispatch basato sulla classe concreta del comando/query; non risolve sottotipi o gerarchie senza estensioni.

- Handler
	- I handler ora implementano interfacce generiche:
		- `CommandHandler<C,R>` con `R handle(C command)` e `Class<?> commandType()`;
		- `QueryHandler<Q,R>` con `R handle(Q query)` e `Class<?> queryType()`;
	- `CreateOrderHandler` implementa `CommandHandler<CreateOrderCommand, OrderId>` e registra `CreateOrderCommand.class` come tipo.
	- `GetOrderHandler` implementa `QueryHandler<GetOrderQuery, Optional<OrderDto>>` e registra `GetOrderQuery.class`.

- Controller
	- `OrderCommandController` invia `CreateOrderCommand` al `CommandBus` e risponde con `201 Created` e header `Location`.
	- `OrderQueryController` invia `GetOrderQuery` al `QueryBus` e ritorna `200 OK` con `OrderDto` o `404 Not Found`.

Flusso CQRS - esempio (creazione ordine)

1. Client -> POST /api/orders con body JSON {"customerName":"Alice","total":100.0}
2. `OrderCommandController` costruisce `CreateOrderCommand` e chiama `commandBus.send(cmd)`.
3. `CommandBus` trova `CreateOrderHandler` e invoca `handle(cmd)`.
4. `CreateOrderHandler` crea l'aggregate `Order` (factory `Order.create(...)`) e chiama `orderRepository.save(order)`.
5. `JpaOrderRepository` converte l'aggregate in `OrderEntity` e salva via `SpringDataOrderRepository` (JPA).
6. Controller ritorna `201 Created` con `Location: /api/orders/{id}`.

Flusso CQRS - esempio (lettura ordine)

1. Client -> GET /api/orders/{id}
2. `OrderQueryController` costruisce `GetOrderQuery` e chiama `queryBus.send(q)`.
3. `QueryBus` trova `GetOrderHandler` e invoca `handle(q)`.
4. `GetOrderHandler` usa `OrderRepository.findById(orderId)` e converte l'aggregate in `OrderDto` tramite `OrderMapper`.
5. Controller ritorna `200 OK` con `OrderDto` o `404 Not Found` se non esiste.

Eventi di dominio
- L'aggregate `Order` registra gli eventi di dominio (es. `OrderCreatedEvent`) internamente e li espone tramite `pullDomainEvents()` per essere pubblicati dall'application layer o da un publisher dedicato. Questa demo registra l'evento ma non lo pubblica su un bus esterno: è lasciato come estensione naturale (es. ApplicationEventPublisher, Kafka, ecc.).

Testing
- Unit tests:
	- I handler possono essere unit-testati con Mockito; ad esempio `CreateOrderHandlerTest` verifica che venga invocato `OrderRepository.save(...)` e che venga restituito un `OrderId` valido.
- Integration tests:
	- `OrderIntegrationTest` usa `@SpringBootTest(webEnvironment = RANDOM_PORT)` e `TestRestTemplate` per esercitare gli endpoint REST con H2 in-memory.

Configurazione e file importanti
- `pom.xml` — Maven, dipendenze Spring Boot 3.5.7, Java 21
- `src/main/resources/application.yml` — configurazione datasource H2, JPA e logging
- `src/main/java/it/alf/ddd/DddCqrsDemoApplication.java` — entry point

Esempi di richieste (curl / PowerShell)

Creare un ordine:

```pwsh
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d '{"customerName":"Alice","total":100.0}' -i
```

Ottenere un ordine:

```pwsh
curl http://localhost:8080/api/orders/<id> -i
```

Come costruire ed eseguire

1. Build + test

```pwsh
mvn clean test
```

2. Avviare l'applicazione (sviluppo)

```pwsh
mvn spring-boot:run
```

Note su estensioni possibili
- Migliorare la risoluzione dei handler per supportare gerarchie di comandi/queries o nomi stringa come chiavi.
- Implementare un CommandBus/QueryBus asincrono (CompletableFuture) per separare write model e read model in modo più marcato.
- Pubblicare eventi di dominio usando `ApplicationEventPublisher` o una coda esterna (Kafka, RabbitMQ) al termine del salvataggio dell'aggregate.

Contatti e next steps
- Se vuoi, posso:
	- migliorare la tipizzazione del bus per eliminare cast nelle controller;
	- aggiungere un semplice publisher di eventi di dominio e un subscriber di esempio;
	- creare un repository GitHub e pushare il progetto.

Grazie — se vuoi che prolunghi la documentazione con diagrammi (sequenza o architettura), te li genero e li aggiungo al repository.

---

## Stato attuale: compatibilità 12-factor e Cloud Native

Questo progetto è predisposto per un uso cloud-native seguendo i principi delle "12-Factor App". Di seguito lo stato attuale e le istruzioni operative, senza riferimenti a chi ha effettuato modifiche.

### 1) Configurazione (Factor III: Config)
- Le impostazioni che variano tra gli ambienti sono esposte tramite variabili d'ambiente. Le variabili riconosciute includono (nomi standard Spring):
	- `SPRING_DATASOURCE_URL` — URL JDBC del database (es. `jdbc:postgresql://host:5432/db`). Default: `jdbc:h2:mem:ddd;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` (H2 in-memory)
	- `SPRING_DATASOURCE_USERNAME` — username del DB (default: `sa`)
	- `SPRING_DATASOURCE_PASSWORD` — password del DB (default: vuota)
	- `SPRING_DATASOURCE_DRIVER` — driver JDBC (default: `org.h2.Driver`)
	- `PORT` — porta HTTP su cui l'app si mette in ascolto (default: `8080`). L'app usa `server.port=${PORT:8080}`.

Esempio (PowerShell):

```pwsh
$env:PORT=8081
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://db:5432/ddd'
$env:SPRING_DATASOURCE_USERNAME='user'
$env:SPRING_DATASOURCE_PASSWORD='pass'
mvn spring-boot:run
```

### 2) Backing services (Factor IV)
- In ambiente di sviluppo viene usato H2 in-memory. In produzione è previsto l'uso di un backing service esterno (es. Postgres, MySQL). Fornire le credenziali/URL tramite le env vars sopra.

### 3) Port binding (Factor V)
- L'app è progettata come processo stateless che espone HTTP sulla porta definita da `PORT`. Questo consente l'esecuzione in container e PaaS.

### 4) Logs (Factor VI)
- Il logging utilizza lo standard di Spring Boot che scrive su stdout/stderr. I log sono quindi stream di eventi e possono essere raccolti da un log aggregator.

### 5) Process model (Factor II)
- L'app è pensata come processo singolo e stateless: lo stato permanente risiede nel backing service (DB). Non ci sono dipendenze documentate su storage locale per la persistenza di dominio.

### 6) Containerizzazione
- È presente un `Dockerfile` nella radice del progetto che esegue un build multi-stage (Maven build -> runtime JRE). Il file prende il jar generato in `target/` e lo esegue impostando `server.port` da `PORT`.

Dockerfile: comportamento principale
- Build multi-stage: il primo stage usa l'immagine Maven per compilare e produrre il jar; il secondo stage esegue il jar con Eclipse Temurin JRE.
- Il jar presente in `target/` viene copiato in immagine come `/app/app.jar`.

Esempio: build e run dell'immagine

```pwsh
# Build dell'artefatto e dell'immagine
mvn clean package
docker build -t ddd-cqrs-demo:latest .
# Avvio container mappando la porta
docker run -e PORT=8080 -p 8080:8080 ddd-cqrs-demo:latest
```

### 7) Procfile
- È presente un `Procfile` (formato Heroku/CloudFoundry) che esegue l'app come processo `web` con la sintassi:

```
web: java -Dserver.port=$PORT -jar target/ddd-cqrs-demo-0.0.1-SNAPSHOT.jar
```

### 8) Raccomandazioni per produzione
- Database: usare un DB esterno (es. Postgres) e fornire le credenziali tramite env vars.
- Actuator e health: è consigliabile aggiungere `spring-boot-starter-actuator` per readiness/liveness e monitoring. Configurare le probe Kubernetes in base agli endpoint di health.
- Secrets: per le credenziali sensibili usare un secret manager (Azure Key Vault, AWS Secrets Manager, HashiCorp Vault) o i secret nativi della piattaforma; evitare di mettere segreti direttamente nei file di configurazione.
- Logging: per una pipeline di produzione considerare la scrittura di log in formato JSON per facilitare la raccolta/analisi.

### 9) Esempio di `application.yml` rilevante (valori e fallback)
- `server.port: ${PORT:8080}`
- `spring.datasource.url: ${SPRING_DATASOURCE_URL:jdbc:h2:mem:ddd;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}`
- `spring.datasource.username: ${SPRING_DATASOURCE_USERNAME:sa}`
- `spring.datasource.password: ${SPRING_DATASOURCE_PASSWORD:"")}`

Nota: la configurazione di default mantiene H2 per sviluppo locale; sovrascrivere con le env vars per gli ambienti esterni.

### 10) CI/CD e immagini
- Si raccomanda di aggiungere una pipeline CI che esegua `mvn test` e poi costruisca e pushi l'immagine Docker in un registry (GitHub Packages, DockerHub, ACR, ECR).

### 11) Health endpoints e readiness
- Per Kubernetes o PaaS è utile esporre endpoint di health check. Con Actuator si possono usare `/actuator/health` per readiness e `/actuator/metrics` per monitor.

### 12) Esempi operativi rapidi

PowerShell - build locale e test:
```pwsh
mvn clean test
```

Eseguire in locale con H2 (sviluppo):
```pwsh
mvn spring-boot:run
# l'app ascolta su http://localhost:8080 (o su PORT se impostata)
```

Eseguire in ambiente con Postgres (esempio):
```pwsh
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://db:5432/ddd'
$env:SPRING_DATASOURCE_USERNAME='user'
$env:SPRING_DATASOURCE_PASSWORD='pass'
$env:PORT=8080
mvn spring-boot:run
```

---

Se desideri, è possibile estendere ulteriormente la documentazione con esempi di `application-production.yml`, configurazioni per Actuator, e una GitHub Actions pipeline di esempio per build/test/publish dell'immagine container.

---

## Test e copertura

Questo progetto include una suite di test unitari e di integrazione. I test possono essere eseguiti con Maven:

```pwsh
mvn clean test
```

Test principali presenti nella codebase:
- it.alf.ddd.application.command.CreateOrderHandlerTest — verifica la logica di creazione ordine e la persistenza verso il repository (unit).
- it.alf.ddd.application.cqrs.CommandBusTest — verifica il dispatch dei comandi al relativo handler e comportamento in assenza di handler (unit).
- it.alf.ddd.application.cqrs.QueryBusTest — verifica il dispatch delle query al relativo handler e comportamento in assenza di handler (unit).
- it.alf.ddd.application.query.GetOrderHandlerTest — verifica la restituzione di `OrderDto` tramite repository e mapper (unit).
- it.alf.ddd.interfaces.mapper.OrderMapperTest — verifica la mappatura da domain `Order` a `OrderDto` (unit).
- it.alf.ddd.domain.OrderTest — verifica comportamento dell'aggregate (eventi e reconstitute) (unit).
- it.alf.ddd.OrderIntegrationTest — test di integrazione che avvia il contesto Spring e usa H2 in-memory (integration).

Questi test coprono i percorsi principali del CQRS demo: dispatch, handler, mapping e persistenza in memoria per l'integrazione.

---

## Compatibilità 12-factor e Cloud Native

La configurazione del progetto è orientata a migliorare la conformità ai principi delle "12-Factor App". Di seguito le principali caratteristiche e come usarle.

1) Config (Factor III: Config)
- Tutte le impostazioni che variano tra gli ambienti sono ora facilmente sovrascrivibili tramite variabili d'ambiente. Ad esempio `server.port` è mappato alla variabile `PORT` (fallback a 8080). Le proprietà datasource possono essere fornite tramite le variabili standard Spring (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).

2) Backing services (Factor IV: Backing services)
- In locale il progetto usa H2 in-memory per comodità. In produzione si raccomanda di collegare un DB esterno (Postgres, MySQL, ecc.) fornendone l'URL/credenziali via env vars.

3) Port binding (Factor V: Build, release, run / Port binding)
- L'app espone un unico processo che si lega alla porta definita da `PORT`. Questo permette il deployment in container e su piattaforme PaaS.

4) Logs (Factor VI: Logs)
- L'app utilizza il logging standard di Spring Boot che scrive su stdout/stderr per default. Questo è compatibile con la filosofia 12-factor: i log devono essere stream di eventi.

5) Process model (Factor II: Processes)
- L'app è stateless per quanto riguarda lo storage locale: lo stato di dominio è persistito in un backing service (DB). Non vengono create dipendenze su file locali per persistere dati.

6) Containerizzazione e Procfile
- È presente un `Dockerfile` multi-stage per buildare e produrre un'immagine container che rispetta il binding alla variabile `PORT`.
- È presente un `Procfile` per eseguire l'app su piattaforme che lo richiedono (Heroku/CF style).

Esempi rapidi

Build ed esecuzione locale (Maven):

```pwsh
mvn clean package
mvn spring-boot:run
```

Eseguire usando variabili d'ambiente (PowerShell):

```pwsh
#$PORT è usato per il port binding
$env:PORT=8081
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://db:5432/ddd'
$env:SPRING_DATASOURCE_USERNAME='user'
$env:SPRING_DATASOURCE_PASSWORD='pass'
mvn spring-boot:run
```

Build immagine Docker e run (locale):

```pwsh
# build
docker build -t ddd-cqrs-demo:latest .
# run (mappa porta e imposta PORT env per l'app)
docker run -e PORT=8080 -p 8080:8080 ddd-cqrs-demo:latest
```

Se vuoi, posso:
- aggiungere profile `production` con esempi di configurazione per Postgres;
- aggiungere un `health` endpoint o readiness/liveness probe configuration per Kubernetes;
- creare GitHub Actions per build e publish dell'immagine container.