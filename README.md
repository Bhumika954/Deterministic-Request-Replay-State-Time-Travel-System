## Deterministic Request Replay & State Time-Travel Platform

This repository hosts a multi-service Spring Boot 3 + gRPC system for deterministic request recording and (future) replay across microservices.

At this milestone the focus is on **deterministic recording**: HTTP and gRPC calls are captured with logical scheduler slots and stored in PostgreSQL via the shared runtime library in `debug-runtime`.

### Deterministic recording demo

#### Prerequisites

- Java 17
- Maven 3.8+
- Docker (for running PostgreSQL)

#### 1. Start PostgreSQL

Run a local PostgreSQL container:

```bash
docker run --name detreplay-postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres -e POSTGRES_DB=detreplay -p 5432:5432 -d postgres:16
```

Configure the following common properties (either via environment variables or `application.yml`) for all services and the replay-control-plane:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/detreplay
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: none
```

The Flyway migrations in `replay-control-plane` will create the required tables (`traces`, `events`, `rpc_payloads`).

#### 2. Start services

In separate terminals from the project root:

```bash
# Replay control plane (runs Flyway migrations)
mvn -pl replay-control-plane spring-boot:run

# Inventory service (gRPC server on 9092, HTTP on 8082)
mvn -pl inventory-service spring-boot:run

# Order service (gRPC server on 9091, HTTP on 8081, client to inventory)
mvn -pl order-service spring-boot:run

# Gateway service (HTTP on 8080, client to order)
mvn -pl gateway-service spring-boot:run
```

#### 3. Trigger the demo chain

Call the gateway-service:

```bash
curl http://localhost:8080/demo
```

This will execute the following chain:

- `gateway-service` HTTP `/demo` → gRPC call to `order-service`
- `order-service` gRPC handler → gRPC call to `inventory-service`
- `inventory-service` gRPC handler → executes exactly one async task via `LogicalExecutor` and returns a static message

All HTTP and gRPC calls are recorded via the shared `Recorder` and `RecordingContext`, with logical slots assigned by `LogicalScheduler`.

#### 4. Verify recorded events in PostgreSQL

Find a recent trace and its events (from `psql` or any SQL client):

```sql
SELECT DISTINCT trace_id FROM events ORDER BY created_at DESC LIMIT 5;
```

Then inspect the events for a specific trace:

```sql
SELECT *
FROM events
WHERE trace_id = '<your-trace-id-here>'
ORDER BY logical_timestamp;
```

You should see entries corresponding to:

- HTTP request receive/complete in `gateway-service`
- gRPC send/receive events between gateway → order and order → inventory
- async boundary events for the `inventory-service` background task

##### Demo vs replay APIs

The demo flow uses the dedicated `DemoService.HandleDemo` RPC defined in the `debug.platform.v1` package.  
The `ReplayControl` gRPC APIs are reserved exclusively for the replay engine and control-plane logic and are **not** used by the demo chain.


