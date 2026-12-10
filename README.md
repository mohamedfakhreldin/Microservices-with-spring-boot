# Java Microservices Banking Platform

A cloud-native, event-driven microservices system built with **Java 25**, **Spring Boot 4**, and **Spring Cloud 2025.1**, featuring centralized configuration, service discovery, an OAuth2-secured reactive API gateway, resilient inter-service communication, asynchronous messaging with RabbitMQ, full observability (metrics, logs, and distributed traces), and deployment support for Docker Compose, Kubernetes, and Helm.

---

## Architecture Overview

```mermaid
flowchart LR
    Client([Client / Postman]) -->|"HTTP :8072 + JWT"| GW[Gateway Server\n:8072]
    KC[Keycloak\n:7080 -> :8080] -.->|"JWK Set URI"| GW
    Redis[(Redis\n:6379)] --- GW

    GW -->|"lb://ACCOUNTS"| ACC[Accounts Service\n:8080]
    GW -->|"lb://CARDS"| CRD[Cards Service\n:8081 / host :8082]
    GW -->|"lb://LOANS"| LON[Loans Service\n:8080 / host :8081]

    ACC -->|"OpenFeign + CircuitBreaker"| CRD
    ACC -->|"OpenFeign + CircuitBreaker"| LON

    ACC --- ACCDB[(MySQL accountsdb\n:3309 -> :3306)]
    CRD --- CRDDB[(MySQL cardsdb\n:3308 -> :3306)]
    LON --- LONDB[(MySQL loansdb\n:3307 -> :3306)]

    CS[Config Server\n:8071] -.->|"Config + Git"| ACC & CRD & LON & GW & EUR[Eureka Server\n:8070]
    EUR -.->|"Service Registry"| ACC & CRD & LON & GW

    ACC -->|"send-communication"| RMQ[(RabbitMQ\n:5672 / :15672)]
    RMQ -->|"emailsms-in-0"| MSG[Message Broker\n:9010 / host :9070]
    MSG -->|"communication-sent"| RMQ
    RMQ -->|"updateCommunication-in-0"| ACC

    ACC & CRD & LON & GW & CS & EUR -.->|"OTLP :4318"| Tempo[Grafana Tempo\n:3110 / :4318]
    ACC & CRD & LON & GW & CS & EUR -.->|"/actuator/prometheus"| Prom[Prometheus\n:9090]
    Alloy[Grafana Alloy\n:12345] -.->|"Logs"| Loki[Loki + MinIO\n:3100]
    Tempo & Prom & Loki --> Grafana[Grafana\n:3000]
```

---

## Tech Stack

| Category | Technologies |
| :--- | :--- |
| **Language & Runtime** | Java 25, Eclipse Temurin 25 (`eclipse-temurin:25-jdk`) |
| **Core Frameworks** | Spring Boot (`4.1.0` parent / `4.0.6` in `accounts`), Spring Cloud `2025.1.2` |
| **API Gateway & Security** | Spring Cloud Gateway WebFlux, Spring Security OAuth2 Resource Server / Client, Keycloak `26.4.7` |
| **Service Discovery & Config** | Netflix Eureka Server/Client, Spring Cloud Config Server (Git backend + cipher encryption), Spring Cloud Bus AMQP |
| **Inter-Service & Resilience** | Spring Cloud OpenFeign, Resilience4j (Circuit Breaker, Retry, Time Limiter, Rate Limiter), Redis (`redis:alpine`) |
| **Messaging** | Spring Cloud Stream, RabbitMQ `4-management` |
| **Persistence** | Spring Data JPA, MySQL, H2 Console (dev), `schema.sql` initialization |
| **API Docs** | Springdoc OpenAPI (`3.0.0`) |
| **Observability** | OpenTelemetry (`2.12.0`), Micrometer Prometheus, Grafana, Prometheus, Grafana Tempo (`2.9.0`), Grafana Loki + MinIO, Grafana Alloy |
| **Packaging & Orchestration** | Maven Wrapper, Docker, Docker Compose, Jib (`cards`), Paketo Buildpacks (`loans`), Kubernetes, Helm |

---

## Repository Structure

```text
.
├── pom.xml                        # Root multi-module Maven POM
├── common-parent/                 # Shared POM for cards and loans (JPA, Eureka, Feign, OTel, Config, Bus)
├── accounts/                      # Accounts & Customer aggregation microservice
├── cards/                         # Cards microservice
├── loans/                         # Loans microservice
├── configserver/                  # Spring Cloud Config Server (Git + encryption + monitor)
├── eurekaserver/                  # Netflix Eureka service registry
├── gatewayserver/                 # Reactive API Gateway, OAuth2 JWT security, rate limiting, tracing
├── messegebroker/                 # Spring Cloud Stream event consumer/producer (email|sms)
├── docker-compose/
│   ├── default/                   # Full local stack (DBs, infra, microservices, observability)
│   ├── qa/                        # QA Compose configuration
│   ├── prod/                      # Production Compose configuration
│   └── observability/             # Grafana, Prometheus, Tempo, Loki, MinIO, Alloy configs
├── kubernetes/                    # Raw Kubernetes Deployment/Service/ConfigMap YAML manifests
└── helm/
    ├── environments/dev-env/      # Umbrella Helm chart deploying all services & DBs
    ├── helm-common/               # Generic Helm template library
    ├── microservices-common/      # Shared microservice Helm chart templates
    ├── microservices-services/    # Service-specific Helm subcharts (accounts, cards, loans, dbs, etc.)
    └── alloy|grafana|keycloak|loki|prometheus|rabbitmq|tempo/  # Standalone Helm charts
```

---

## Services & Ports

| Module / Container | Description | Internal Port | Host Port (Default Compose) | Local MySQL / Store |
| :--- | :--- | :---: | :---: | :--- |
| `eurekaserver` | Service discovery registry | `8070` | `8070` | — |
| `configserver` | Centralized config & encryption server | `8071` | `8071` | Git repo |
| `gatewayserver` | Reactive API Gateway & OAuth2 resource server | `8072` | `8072` | Redis (`6379`) |
| `accounts` | Accounts, Customers & Feign aggregation | `8080` | `8080` | `accountsdb` (`3309` -> `3306`) |
| `loans` | Loans CRUD service | `8080` | `8081` | `loansdb` (`3307` -> `3306`) |
| `cards` | Cards CRUD service | `8081` | `8082` | `cardsdb` (`3308` -> `3306`) |
| `messegebroker` | Spring Cloud Stream `email\|sms` processor | `9010` | `9070` | RabbitMQ (`5672`) |
| `keycloak` | OIDC / OAuth2 identity provider (`admin`/`admin`) | `8080` | `127.0.0.1:7080` | — |
| `rabbitmq` | AMQP broker & Spring Cloud Bus (`guest`/`guest`) | `5672`, `15672` | `5672`, `15672` | — |
| `redis` | Gateway rate-limiter backing store | `6379` | `6379` | `./redis-data` |

### Observability Ports (Docker Compose)

| Tool | Port(s) | Purpose |
| :--- | :---: | :--- |
| **Grafana** | `3000` | Dashboards & unified UI (anonymous Admin enabled locally) |
| **Prometheus** | `9090` | Scrapes `/actuator/prometheus` across services every 15s |
| **Tempo** | `3110` (HTTP), `4317` (OTLP gRPC), `4318` (OTLP HTTP) | Distributed tracing backend |
| **Loki Gateway (Nginx)** | `3100` (`3101` read, `3102` write) | Log aggregation backed by MinIO |
| **Grafana Alloy** | `12345` | Collects Docker container logs and ships to Loki |

---

## API Endpoints & Gateway Routing

### Gateway Routes (`GatewayserverApplication`)

All client traffic enters through `gatewayserver` (`http://localhost:8072`), which applies:
- **Path Rewriting**: `/microservice/<service>/**` → `/**`
- **Correlation ID Filters**: `RequestTraceFilter` and `ResponseTraceFilter` inject and return the `tmkor-correlation-id` header.
- **Response Header**: Adds `X-Response-time`.
- **Resilience**:
  - `accounts_route` (`lb://ACCOUNTS`): Resilience4j circuit breaker (`accountsCircuitBreaker`, 5s timeout) falling back to `GET /fallback`.
  - `loans_route` (`lb://LOANS`): Redis rate limiter (`1` req/s replenish, burst `1`, keyed by `user` request header, defaulting to `unknown`) + 3 GET retries with exponential backoff.
  - `cards_route` (`lb://CARDS`): 3 GET retries with exponential backoff.

> **Note on Security & Gateway Paths**:
> - `SecurityConfig` permits all `HTTP GET` requests and enforces Keycloak realm roles (`ROLE_ACCOUNTS`, `ROLE_LOANS`, `ROLE_CARDS` via `KeycloakRoleConverter`) on `/microservices/accounts/**`, `/microservices/loans/**`, and `/microservices/cards/**`, requiring authentication for any other non-GET exchange.
> - Notice that `GatewayserverApplication` defines route predicates under `/microservice/...` (singular), whereas `SecurityConfig` role matchers reference `/microservices/...` (plural). Keep this in mind when testing protected non-GET routes through the gateway.

### REST Endpoints

#### Accounts & Customer (`accounts`) — Base path `/api/accounts`

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/accounts` | Create customer & savings account; publishes `AccountMsgDto` to RabbitMQ |
| `GET` | `/api/accounts/fetch?mobileNumber=...` | Fetch customer and account details (10-digit `@ValidMobile`) |
| `PUT` | `/api/accounts` | Update customer and/or account details |
| `DELETE` | `/api/accounts?mobileNumber=...` | Delete customer and account |
| `GET` | `/api/accounts/customer?mobileNumber=...` | Aggregate customer, account, cards, and loans via Feign clients |
| `GET` | `/api/accounts/info` | Return config-server contact info (`@Retry`) |
| `GET` | `/api/accounts/sayHello` | Sample endpoint guarded by `@RateLimiter(name = "sayHello")` |

#### Cards (`cards`) — Base path `/api/cards`

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/cards?mobileNumber=...` | Create a card for a mobile number |
| `GET` | `/api/cards/fetch?mobileNumber=...` | Fetch card details |
| `PUT` | `/api/cards` | Update card details |
| `DELETE` | `/api/cards?mobileNumber=...` | Delete card |
| `GET` | `/api/cards/info` | Return config-server contact info |

#### Loans (`loans`) — Base path `/api/loans`

| Method | Path | Description |
| :--- | :--- | :--- |
| `POST` | `/api/loans` | Create a loan |
| `GET` | `/api/loans/fetch?mobileNumber=...` | Fetch loan details |
| `PUT` | `/api/loans` | Update loan details |
| `DELETE` | `/api/loans?mobileNumber=...` | Delete loan |
| `GET` | `/api/loans/info` | Return config-server contact info |

Swagger / OpenAPI UI is available on each service via Springdoc (`/swagger-ui.html`).

---

## Event-Driven Messaging Flow

1. Creating an account in `accounts` (`AccountServiceImpl#sendCommunication`) emits an `AccountMsgDto` (`email`, `accountNumber`, `name`, `mobileNumber`) via `StreamBridge` to binding `sendCommunication-out-0` (RabbitMQ exchange/destination `send-communication`).
2. `messegebroker` consumes from `emailsms-in-0` (`send-communication`), runs the composed Spring Cloud Function `email|sms`, and publishes the resulting account number to `emailsms-out-0` (`communication-sent`).
3. `accounts` consumes from `updateCommunication-in-0` (`communication-sent`) via `AccountFunction#updateCommunication`.

---

## Getting Started

### Prerequisites

- **Java 25 JDK** and **Maven** (or the included `mvnw` / `mvnw.cmd` wrappers in each module)
- **Docker** & **Docker Compose**
- *(Optional)* **kubectl** and **Helm** for cluster deployment

### 1. Build the Project & JARs

Build all modules from the root directory (or run `mvn clean package` inside individual modules so Dockerfiles can copy `target/*.jar`):

```bash
mvn clean package -DskipTests
```

Run tests across all modules:

```bash
mvn test
```

> **Note**: Each service `Dockerfile` copies `target/*.jar`, so JARs must be built before running `docker compose up --build`.
> Alternatively, `cards` configures `jib-maven-plugin` (`mvn compile jib:dockerBuild`) and `loans` configures `spring-boot-maven-plugin` OCI image building (`mvn spring-boot:build-image`).

### 2. Run with Docker Compose (Recommended)

The `docker-compose/default/docker-compose.yml` file includes `microservices-db.yml` and `../observability/loki/docker-compose.yaml` to bring up databases, Keycloak, Redis, RabbitMQ, all Spring Boot microservices, and the full Grafana/Prometheus/Tempo/Loki/Alloy stack:

```bash
cd docker-compose/default
docker compose up -d --build
```

Verify key dashboards & endpoints once containers are healthy:
- **Eureka Dashboard**: http://localhost:8070
- **Config Server Health**: http://localhost:8071/actuator/health
- **API Gateway**: http://localhost:8072
- **Keycloak Admin**: http://localhost:7080 (`admin` / `admin`)
- **RabbitMQ Management**: http://localhost:15672 (`guest` / `guest`)
- **Grafana**: http://localhost:3000
- **Prometheus**: http://localhost:9090

To tear down:

```bash
cd docker-compose/default
docker compose down
```

QA and Prod Compose variants are also available under `docker-compose/qa/` and `docker-compose/prod/`.

### 3. Run Locally Without Docker (Java Only)

If running services directly via Maven/IDE, ensure MySQL (`3307` for `loansdb`, `3308` for `cardsdb`, `3309` for `accountsdb`), RabbitMQ (`5672`), Redis (`6379`), and Keycloak (`7080`) are running locally, then start services in dependency order:

1. `configserver` (`8071`)
2. `eurekaserver` (`8070`)
3. `accounts` (`8080`), `cards` (`8081`), `loans` (`8080` — override `SERVER_PORT` if running alongside `accounts` locally), `messegebroker` (`9010`)
4. `gatewayserver` (`8072`)

### 4. Deploy to Kubernetes

Raw manifests are located in `kubernetes/`:

```bash
kubectl apply -f kubernetes/configmaps.yml
kubectl apply -f kubernetes/microservices-db.yml
kubectl apply -f kubernetes/rabbitmq.yml
kubectl apply -f kubernetes/keyclock.yml
kubectl apply -f kubernetes/configserver.yml
kubectl apply -f kubernetes/eurekaserver.yml
kubectl apply -f kubernetes/accounts.yml
kubectl apply -f kubernetes/cards.yml
kubectl apply -f kubernetes/loans.yml
kubectl apply -f kubernetes/gateayserver.yml
```

*(Note: verify container images are built/loaded into your cluster since manifests such as `accounts.yml` specify `imagePullPolicy: Never`.)*

### 5. Deploy with Helm

An umbrella chart is provided at `helm/environments/dev-env/` referencing `microservices-common`, `configserver`, `eurekaserver`, `accounts`, `cards`, `loans`, `gatewayserver`, `messege`, and `dbs`:

```bash
helm dependency build helm/environments/dev-env
helm install microservices-dev helm/environments/dev-env
```

Supporting infrastructure charts (`keycloak`, `rabbitmq`, `grafana`, `prometheus`, `loki`, `tempo`, `alloy`) are also located under `helm/`.

---

## Configuration & Security Notes

- **Config Server Backend**: `configserver` pulls configuration from `https://github.com/mohamedfakhreldin/Microservices-with-spring-boot-env-files.git` (`main` branch) by default (`spring.profiles.active: git`). Sample config files are also present in `configserver/src/main/resources/config/`.
- **Symmetric Encryption**: `configserver` is configured with `encrypt.key` for `{cipher}` properties (e.g., `accounts.message` in `accounts.yml`).
- **Local Credentials**: Default dev credentials (`root`/`root` for MySQL, `guest`/`guest` for RabbitMQ, `admin`/`admin` for Keycloak, and the dev `encrypt.key`) are intended strictly for local development and should be replaced via secrets/environment variables in production.

