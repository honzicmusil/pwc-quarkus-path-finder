# PathFinder - Country Land Route Finder (Quarkus)

Quarkus + Kotlin service that calculates the shortest **land route** between two countries using their shared borders.

This is a Quarkus recreation of the original [Spring Boot PathFinder](../pwc-sb-path-finder), built as a **Backend Developer Test for PwC**.

## Quick Start

### Prerequisites

- **Java 21+**
- **Docker** (for PostgreSQL — required both for tests and for running the app)

### Option A: Run with Docker PostgreSQL (recommended)

**Linux / macOS:**
```bash
# 1. Clone the repository
git clone <repository-url>
cd pwc-quarkus-path-finder

# 2. Start PostgreSQL in Docker
docker run -d --name pathfinder-db \
  -e POSTGRES_DB=pathfinder \
  -e POSTGRES_USER=pathfinder \
  -e POSTGRES_PASSWORD=pathfinder \
  -p 5432:5432 \
  postgres:16-alpine

# 3. Build the project (runs all tests + quality checks)
./gradlew clean build

# 4. Start the application
./gradlew :application:quarkusDev
```

**Windows (CMD):**
```cmd
:: 1. Clone the repository
git clone <repository-url>
cd pwc-quarkus-path-finder

:: 2. Start PostgreSQL in Docker
docker run -d --name pathfinder-db ^
  -e POSTGRES_DB=pathfinder ^
  -e POSTGRES_USER=pathfinder ^
  -e POSTGRES_PASSWORD=pathfinder ^
  -p 5432:5432 ^
  postgres:16-alpine

:: 3. Build the project (runs all tests + quality checks)
gradlew.bat clean build

:: 4. Start the application
gradlew.bat :application:quarkusDev
```

**Windows (PowerShell):**
```powershell
# 1. Clone the repository
git clone <repository-url>
cd pwc-quarkus-path-finder

# 2. Start PostgreSQL in Docker
docker run -d --name pathfinder-db `
  -e POSTGRES_DB=pathfinder `
  -e POSTGRES_USER=pathfinder `
  -e POSTGRES_PASSWORD=pathfinder `
  -p 5432:5432 `
  postgres:16-alpine

# 3. Build the project (runs all tests + quality checks)
.\gradlew.bat clean build

# 4. Start the application
.\gradlew.bat :application:quarkusDev
```

The application will be available at:

| URL | Description |
|-----|-------------|
| http://localhost:8080/routing/CZE/ITA | Example route request |
| http://localhost:8080/q/swagger-ui | Interactive API documentation (Swagger UI) |
| http://localhost:8080/q/health | Health check endpoints |

> **Tip:** These URLs are also printed in the application log at startup.

### Option B: Run without Docker (external PostgreSQL)

If you have a PostgreSQL instance running elsewhere, override the connection settings:

**Linux / macOS:**
```bash
./gradlew :application:quarkusDev \
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://HOST:PORT/DB \
  -Dquarkus.datasource.username=USER \
  -Dquarkus.datasource.password=PASS
```

**Windows (CMD):**
```cmd
gradlew.bat :application:quarkusDev ^
  -Dquarkus.datasource.jdbc.url=jdbc:postgresql://HOST:PORT/DB ^
  -Dquarkus.datasource.username=USER ^
  -Dquarkus.datasource.password=PASS
```

**Windows (PowerShell):**
```powershell
.\gradlew.bat :application:quarkusDev `
  '-Dquarkus.datasource.jdbc.url=jdbc:postgresql://HOST:PORT/DB' `
  '-Dquarkus.datasource.username=USER' `
  '-Dquarkus.datasource.password=PASS'
```

> **Note:** Tests use **Quarkus Dev Services** which automatically starts a disposable PostgreSQL container in Docker. Docker is therefore required for `./gradlew build` regardless of how you run the application.

### Option C: Run as a Docker container

Build an OCI image with Jib (no Dockerfile needed) and run it:

**Linux / macOS:**
```bash
# Build the image
./gradlew :application:imageBuild

# Run (assumes PostgreSQL is accessible at host.docker.internal)
docker run -p 8080:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://host.docker.internal:5432/pathfinder \
  -e QUARKUS_DATASOURCE_USERNAME=pathfinder \
  -e QUARKUS_DATASOURCE_PASSWORD=pathfinder \
  pwc-quarkus-path-finder:latest
```

**Windows (CMD):**
```cmd
:: Build the image
gradlew.bat :application:imageBuild

:: Run (assumes PostgreSQL is accessible at host.docker.internal)
docker run -p 8080:8080 ^
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://host.docker.internal:5432/pathfinder ^
  -e QUARKUS_DATASOURCE_USERNAME=pathfinder ^
  -e QUARKUS_DATASOURCE_PASSWORD=pathfinder ^
  pwc-quarkus-path-finder:latest
```

**Windows (PowerShell):**
```powershell
# Build the image
.\gradlew.bat :application:imageBuild

# Run (assumes PostgreSQL is accessible at host.docker.internal)
docker run -p 8080:8080 `
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:postgresql://host.docker.internal:5432/pathfinder `
  -e QUARKUS_DATASOURCE_USERNAME=pathfinder `
  -e QUARKUS_DATASOURCE_PASSWORD=pathfinder `
  pwc-quarkus-path-finder:latest
```

## Why Quarkus over Spring Boot?

This project was deliberately recreated in Quarkus to demonstrate the concrete benefits for cloud-native microservices.

### Head-to-Head Comparison

| Aspect | Spring Boot | Quarkus | Advantage |
|--------|-------------|---------|-----------|
| **Startup time (JVM)** | 3-5 seconds | 0.8-1.5 seconds | Quarkus ~3x faster startup |
| **Native compilation** | GraalVM support (experimental, complex) | First-class GraalVM native-image | Quarkus: 10-50ms startup, production-ready |
| **Memory (JVM RSS)** | ~200-350 MB | ~100-180 MB | Quarkus ~50% less memory |
| **Memory (native)** | Not practical | ~30-50 MB | Quarkus: order-of-magnitude savings |
| **Build-time processing** | Runtime reflection + classpath scanning | Compile-time CDI, bytecode generation | Quarkus: no reflection overhead at runtime |
| **Dev experience** | Spring DevTools (restart-based) | Continuous testing + live reload (no restart) | Quarkus: instant feedback, tests run on save |
| **Container image size** | ~300 MB (JVM), no practical native | ~200 MB (JVM), ~80 MB (native) | Quarkus: smaller images, faster pulls |
| **Standards** | Proprietary Spring annotations | Jakarta EE, MicroProfile, CDI standards | Quarkus: vendor-neutral, portable skills |
| **Kubernetes** | Requires Spring Cloud or manual config | Built-in Kubernetes/OpenShift extensions | Quarkus: zero-config K8s manifests |
| **Reactive stack** | WebFlux (separate programming model) | Unified reactive + imperative (Vert.x) | Quarkus: single stack, no paradigm split |
| **Extension ecosystem** | Spring Boot starters | Quarkus extensions (build-time optimized) | Both mature; Quarkus extensions are AOT-aware |
| **Serverless / FaaS** | Cold starts make it impractical | Native images ideal for Lambda/Cloud Functions | Quarkus: designed for serverless |

### Cost Impact at Scale

| Scenario | Spring Boot | Quarkus (JVM) | Quarkus (Native) |
|----------|-------------|---------------|-------------------|
| **10 replicas, 512 MB each** | 5 GB RAM | 2.5 GB RAM | 0.5 GB RAM |
| **Scale-to-zero (restart)** | 3-5s latency spike | 1s latency spike | 50ms (transparent) |
| **Monthly cloud cost (est.)** | ~$150/mo | ~$75/mo | ~$15/mo |
| **CI/CD build time** | Baseline | Similar | +5 min (native), offset by smaller deploys |

> **Bottom line:** For this PathFinder service, Quarkus cuts runtime memory by 50% (JVM) or 90% (native), starts 3-10x faster, and enables serverless deployment patterns that are impractical with Spring Boot. At enterprise scale with hundreds of microservices, these savings compound into significant infrastructure cost reductions.

## Architecture

Multi-module Gradle project following hexagonal (ports & adapters) architecture:

```
pwc-quarkus-path-finder/
  model/          Domain model (Country, RouteNotFoundException)
  db/             JPA entities, repositories, Liquibase migrations
  service/        BFS route-finding algorithm
  rest-client/    Country data loading (URL + classpath fallback)
  rest-server/    REST API, validation, exception handling
  application/    Composition root, Quarkus entry point
  report/         Aggregated JaCoCo coverage report
  config/         detekt configuration
```

## How It Works

### Startup Sequence

1. **Liquibase** creates/migrates the database schema (`country` + `country_border` tables)
2. **Hibernate** validates JPA entity mappings against the schema (`strategy: validate`)
3. **CountryDataInitializer** (`@Observes StartupEvent`) checks if the database is empty:
   - **Empty DB**: Fetches country JSON (URL with retry/circuit-breaker, or classpath fallback), parses it, and persists 250 countries with their borders
   - **DB populated**: Skips — data is already loaded
   - **All sources unavailable**: Logs an error and shuts down gracefully
4. **RouteService** (`@Observes StartupEvent`) loads all countries from the DB into an **in-memory sorted adjacency map**
5. **Vert.x** starts on port 8080 — all route requests are served from memory with zero DB queries

### Data Source Configuration

The application loads country data (250 countries with border information) from a configurable source. This is controlled by properties in `application.yaml`:

```yaml
country-data:
  source: url                     # "url" or "classpath"
  url: https://raw.githubusercontent.com/mledoze/countries/master/countries.json
  classpath-path: countries.json  # fallback file bundled in the JAR
```

**URL mode** (default: `country-data.source=url`): The application fetches the full country dataset from GitHub on first startup. The URL fetch is protected by MicroProfile Fault Tolerance:

- **@Retry** — 3 attempts with exponential backoff (2s, 4s, 8s)
- **@CircuitBreaker** — if all retries fail, **@Fallback** automatically delegates to the classpath file

**Classpath mode** (`country-data.source=classpath`): The application reads the bundled `countries.json` directly from the JAR. Useful for offline environments, air-gapped deployments, or testing.

**Idempotent loading**: On every startup, the application checks if the database already contains data. If the `country` table is not empty, the data loading step is skipped entirely — data is loaded **only once** on first startup.

> **Data freshness:** If the upstream dataset changes (new countries, changed borders), truncate the `country` and `country_border` tables or drop the database to trigger a fresh import.

**Failure handling**: If both the URL fetch and the classpath fallback fail (no network and no bundled file), the application logs an error message and **shuts down gracefully** — it cannot operate without country data.

### Route Algorithm: Why BFS over Dijkstra?

The route-finding algorithm uses **Breadth-First Search (BFS)** rather than Dijkstra's algorithm. This is a deliberate choice:

| | BFS | Dijkstra |
|---|-----|----------|
| **Edge weights** | All equal (unweighted) | Supports variable weights |
| **Time complexity** | O(V + E) | O((V + E) log V) with a priority queue |
| **Data structure** | Simple FIFO queue | Priority queue (min-heap) |
| **Shortest path** | Guaranteed for unweighted graphs | Guaranteed for weighted graphs |

In our domain, every border crossing has **equal cost** — traveling from CZE to AUT costs the same as from AUT to ITA. There are no distances, travel times, or other weights. This makes the graph **unweighted**, and BFS is the optimal algorithm:

- **Simpler** — FIFO queue vs priority queue, fewer lines of code to maintain
- **Faster** — O(1) queue operations vs O(log V) heap operations per node
- **Exact fit** — Dijkstra solves a more general (weighted) problem we don't have

BFS explores neighbours in **alphabetical order** (sorted `TreeSet`) which guarantees deterministic results across JVM restarts.

## API

### Find a land route

```
GET /routing/{origin}/{destination}
```

Both parameters must be **ISO 3166-1 alpha-3** country codes (3 uppercase letters).

**Success (200)**:
```bash
curl http://localhost:8080/routing/CZE/ITA
```
```json
{"route": ["CZE", "AUT", "ITA"]}
```

**No land route (400)**:
```bash
curl http://localhost:8080/routing/CZE/AUS
```
```json
{"status": 400, "message": "No land route found from CZE to AUS"}
```

**Unknown country (400)**:
```bash
curl http://localhost:8080/routing/XXX/CZE
```
```json
{"status": 400, "message": "Country code 'XXX' not found"}
```

**Invalid format (400)** — codes must be exactly 3 uppercase letters (`[A-Z]{3}`):
```bash
curl http://localhost:8080/routing/XX/CZE
```
```json
{"status": 400, "message": "findRoute.origin: Must be a valid 3-letter country code"}
```

> Inputs like `X`, `XX`, `12`, `cze`, `CZEE` are all rejected with HTTP 400.

**Rate limit exceeded (429)** / **Circuit breaker open (503)**: MicroProfile Fault Tolerance protections return appropriate HTTP status codes.

### Swagger UI

Interactive API documentation is available at:
```
http://localhost:8080/q/swagger-ui
```

## Configuration

Key settings in `application/src/main/resources/application.yaml`:

| Property | Default | Description |
|----------|---------|-------------|
| `country-data.source` | `url` | Data source: `url` (fetch from GitHub) or `classpath` (bundled JSON) |
| `country-data.url` | `https://raw.githubusercontent.com/mledoze/countries/master/countries.json` | Remote URL for country JSON |
| `country-data.classpath-path` | `countries.json` | Classpath fallback resource |
| `quarkus.http.port` | `8080` | HTTP server port |

### Fault Tolerance

Resilience settings are externalized to `application.yaml` using the MicroProfile Fault Tolerance configuration convention (`ClassName/method/Annotation/param`). Only class-reference parameters (`skipOn`, `retryOn`, `fallbackMethod`) remain in annotations as they are not externally configurable.

| Setting | Default | Description |
|---------|---------|-------------|
| `RoutingController/.../RateLimit/value` | `100` | Max requests per rate-limit window |
| `RoutingController/.../RateLimit/window` | `1` (second) | Rate-limit window duration |
| `UrlCountryDataLoader/.../Retry/maxRetries` | `3` | Retry attempts for URL fetch |
| `UrlCountryDataLoader/.../Retry/delay` | `2000` ms | Initial retry delay |
| `UrlCountryDataLoader/.../ExponentialBackoff/factor` | `2` | Backoff multiplier (2s, 4s, 8s) |
| `UrlCountryDataLoader/.../CircuitBreaker/delay` | `30000` ms | CB open-state duration |
| `RoutingController/.../CircuitBreaker/delay` | `10000` ms | CB open-state duration |

## Quality Gates

| Tool | Purpose | Threshold |
|------|---------|-----------|
| **JaCoCo** | Code coverage | >= 95% line coverage per module |
| **ktlint** | Kotlin code style | Zero violations |
| **detekt** | Static analysis | Zero violations (`maxIssues: 0`) |

All checks run automatically during `./gradlew build` and fail the build on any violation.

## Testing

- **Unit tests**: Per-module with MockK, >= 95% coverage (most modules at 100%)
- **Integration tests**: Full stack with Quarkus Dev Services (auto-provisioned PostgreSQL)
  - Positive route tests (short + long distance with exact path verification)
  - Negative tests (islands, disconnected continents, invalid codes, validation)
  - Resilience tests (circuit breaker skip-on, rate limiter, retry + fallback)

Run all tests:

**Linux / macOS:**
```bash
./gradlew clean build
```

**Windows:**
```cmd
gradlew.bat clean build
```

Coverage reports are generated at:
- Per-module: `{module}/build/reports/jacoco/test/html/index.html`
- Application (Quarkus JaCoCo): `application/build/jacoco-report/index.html`

## Country Data

The bundled `countries.json` contains 250 countries sourced from [mledoze/countries](https://github.com/mledoze/countries) (165 with land borders, 85 islands).
