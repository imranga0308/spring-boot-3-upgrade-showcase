# HR Leave Workflow — Spring Boot 2.7 → 3.4 upgrade showcase

Production-style POC for migrating a stateless JWT-backed leave approval API from **Spring Boot 2.7 / Java 11** to **Spring Boot 3.4 / Java 21**. Domain rules are real (balances, overlap detection, manager → HR routing, audit), not a toy CRUD demo.

Author: [Rangaswamy H](https://ranga.javatalentnetwork.com/ranga)

## Problem

Teams defer Boot 3 because the breakage is scattered: Jakarta renames, security DSL changes, Hibernate query strictness, MVC path defaults, OpenAPI coordinate changes, and newer JDK/runtime behavior. This repo keeps a **known-good 2.7 baseline** (tag `v1-boot-2.7-java-11`, branch `before-2.7` for the empty starter) and `main` with the upgraded Spring Boot 3.4 / Java 21 service you can review commit-by-commit.

## Architecture

```mermaid
flowchart LR
  subgraph clients
    Web[HR / Employee clients]
  end
  subgraph api[hr-leave-service]
    MVC[Spring MVC controllers]
    SVC[LeaveWorkflowService]
    SEC[JWT filter + SecurityFilterChain]
    MVC --> SEC
    MVC --> SVC
    SVC --> JPA[(PostgreSQL / H2)]
  end
  Web -->|HTTPS JSON| MVC
  Flyway[Flyway migrations] --> JPA
```

| Role | Capabilities |
|------|----------------|
| `EMPLOYEE` | Create/submit leave requests, view own balances |
| `MANAGER` | Approve/reject team requests (first step) |
| `HR_ADMIN` | HR approval step, balance batch/CSV upload, audit read |

## API sketch

| Method | Path | Notes |
|--------|------|--------|
| `POST` | `/api/auth/login` | Returns JWT |
| `POST` | `/api/leave-requests` | Create draft |
| `POST` | `/api/leave-requests/{id}/submit` | Balance + overlap checks |
| `POST` | `/api/leave-requests/{id}/manager-decision` | Manager step |
| `POST` | `/api/leave-requests/{id}/hr-decision` | HR step when required |
| `GET` | `/api/leave-requests` | Pageable list (entity graph on Boot 3) |
| `POST` | `/api/leave-balances/batch` | HR bulk JSON |
| `POST` | `/api/leave-balances/batch/csv` | HR CSV upload |
| `GET` | `/api/audit` | Audit trail for an entity |

OpenAPI UI (Boot 3): `/swagger-ui/index.html`

## Run locally

```bash
# Boot 3.4 (current branch tip)
./gradlew bootRun

# Login (seeded user)
curl -s -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"password"}' \
  http://localhost:8080/api/auth/login
```

Boot 2.7 baseline:

```bash
git checkout v1-boot-2.7-java-11
export JAVA_HOME=/path/to/jdk-11
./gradlew test bootRun
```

Docker Compose (PostgreSQL + app on Java 21 image):

```bash
./gradlew bootJar
docker compose up --build
```

## Breaking changes → fixes (summary)

| Area | Boot 2.7 baseline | Boot 3.4 target |
|------|-------------------|-----------------|
| Packages | `javax.persistence`, `javax.servlet` | `jakarta.*` |
| Security | `WebSecurityConfigurerAdapter`, `antMatchers` | `SecurityFilterChain`, `requestMatchers` |
| Hibernate | Loose enum literals in JPQL | Collection parameters; `@EntityGraph` on list |
| MVC | Trailing slash match enabled | Trailing slash 404; `NoResourceFoundException` handler |
| Errors | Custom `ApiError` JSON | RFC 9457 `ProblemDetail` |
| OpenAPI | `springdoc-openapi-ui` 1.x | `springdoc-openapi-starter-webmvc-ui` 2.x |
| Runtime | Java 11 | Java 21 records, switch patterns, `spring.threads.virtual.enabled` |

Details and code excerpts: [docs/migration-notes.md](docs/migration-notes.md)

## Measured benchmarks (this VM, real runs)

Hardware/software: Linux 6.12 on Intel Xeon, **MemTotal ≈ 16 GB**, OpenJDK **11.0.33** vs **21.0.13**.  
JVM: `-Xms256m -Xmx512m -XX:+UseG1GC`. Script: [scripts/benchmark.sh](scripts/benchmark.sh) (median of 3 startups, 50 warm + 200 timed GETs on `/api/leave-requests`).

| Metric | Boot 2.7 / Java 11 (`v1-boot-2.7-java-11`) | Boot 3.4 / Java 21 (current) |
|--------|-----------------------------------------------|------------------------------|
| Startup (median) | **4.531 s** (runs: 4.526, 4.531, 4.761) | **6.587 s** (runs: 6.586, 6.587, 6.868) |
| RSS after warm traffic | **447 080 KB** | **496 132 KB** |
| List latency p50 | **3.26 ms** | **4.68 ms** |
| List latency p95 | **4.77 ms** | **5.88 ms** |
| Automated tests | 6 passing | 7 passing |

Raw summaries: [docs/benchmark-boot27-java11.txt](docs/benchmark-boot27-java11.txt), [docs/benchmark-boot34-java21.txt](docs/benchmark-boot34-java21.txt).

Boot 3 enables virtual threads; startup and RSS on this small service are not automatically better; measure on your workload.

## Upgrade checklist (practical order)

1. Finish Jakarta dependency alignment (EE APIs, servlet container, Bean Validation).
2. Replace security configuration with `SecurityFilterChain`; retest JWT filter order.
3. Run integration tests; fix Hibernate query and schema validation surprises.
4. Hit every external URL with and without trailing slash; fix clients or mappings.
5. Swap error handling to `ProblemDetail`; map framework 404 types explicitly.
6. Bump Springdoc; verify `/v3/api-docs` and Swagger UI.
7. Move toolchain to Java 21; adopt records where DTOs are immutable; opt into virtual threads only after profiling synchronized/pinning hotspots.
8. Re-run the benchmark script and compare apples-to-apples JVM flags.

## Tests

```bash
./gradlew test
```

Includes Mockito unit tests, `@WebMvcTest` slice (trailing slash behavior), `@DataJpaTest`-style overlap query check, and full `@SpringBootTest` workflow paths.

## Git landmarks

| Ref | Meaning |
|-----|---------|
| `before-2.7` | Initial repo placeholder |
| `v1-boot-2.7-java-11` | Frozen Boot 2.7 / Java 11 baseline |
| `main` | Upgraded Spring Boot 3.4 / Java 21 service (stepwise migration commits) |
