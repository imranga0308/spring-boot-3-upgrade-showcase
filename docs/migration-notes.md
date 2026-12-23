# Spring Boot 2.7 → 3.4 migration notes

This file tracks the breaking areas we hit while moving the HR leave workflow service forward. Each section shows the shape of the change, not a generic checklist.

## 1. `javax.*` → `jakarta.*`

**Before (entity field):**

```java
import javax.persistence.Column;
import javax.persistence.Entity;
```

**After:**

```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
```

Servlet and validation imports move the same way (`jakarta.servlet`, `jakarta.validation`). A plain package rename across `src/main` and `src/test` is enough; missing one import fails at compile time, not at runtime.

## 2. Spring Security 5.7 → 6.4

**Before:** `WebSecurityConfigurerAdapter` + `antMatchers`.

```java
http.authorizeRequests()
    .antMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
    .anyRequest().authenticated();
```

**After:** `SecurityFilterChain` bean + `requestMatchers`.

```java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
    .anyRequest().authenticated());
```

`@EnableGlobalMethodSecurity` becomes `@EnableMethodSecurity`. Register `AuthenticationManager` from `AuthenticationConfiguration` instead of overriding `authenticationManagerBean()`.

**JWT (jjwt 0.12):** `parserBuilder()` / `setSigningKey` become `parser().verifyWith(key).build().parseSignedClaims(token)`.

## 3. Hibernate 6 / JPA queries

**JPQL enum literals** in `NOT IN ('DRAFT', ...)` stopped working reliably. We bound a collection parameter instead:

```java
@Query("... and lr.status not in :ignored ...")
List<LeaveRequest> findOverlapping(..., @Param("ignored") Collection<LeaveRequestStatus> ignored);
```

**N+1 on leave list:** Boot 2.7 baseline loaded `LeaveRequest` and touched `employee` in the mapper (one query per row). After upgrade, `findAllForListing` uses `@EntityGraph(attributePaths = "employee")` so the list endpoint stays on two queries.

Sequence `@SequenceGenerator` definitions stayed; Hibernate 6 is stricter about DDL validation—keep Flyway as source of truth (`ddl-auto: validate`).

## 4. MVC trailing slash + errors

Boot 2.7 enabled trailing-slash matching in `WebMvcConfig`. Boot 3 defaults to **no** trailing slash: `GET /api/leave-requests/` returns `NoResourceFoundException`.

Map that exception in `@RestControllerAdvice`; otherwise a 404 becomes a 500:

```java
@ExceptionHandler(NoResourceFoundException.class)
public ProblemDetail noResource(NoResourceFoundException ex, HttpServletRequest request) { ... }
```

Ad-hoc `ApiError` JSON gave way to RFC 9457 `ProblemDetail` for application and validation failures.

## 5. Springdoc OpenAPI v1 → v2

Dependency swap:

```gradle
// 1.x
implementation 'org.springdoc:springdoc-openapi-ui:1.7.0'
// 2.x
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.3'
```

Swagger UI remains under `/swagger-ui/index.html`; OpenAPI JSON under `/v3/api-docs`.

## 6. Java 21

- Request/response DTOs became `record` types where validation annotations still apply.
- HR routing uses switch on `LeaveType` (sick always needs HR; annual/unpaid only when > 5 days).
- `spring.threads.virtual.enabled: true` turns on virtual threads for the web stack.

**Virtual threads caveat:** any synchronized block or native pin on the request thread reduces the benefit. This service is mostly DB-bound; we did not mark servlets synchronized, but third-party libraries might—profile before assuming free scalability.

## 7. Tests that caught regressions

| Layer | Test |
|--------|------|
| Unit | `LeaveWorkflowServiceTest` — overlap + submit transitions |
| Slice | `LeaveRequestControllerWebTest` — trailing slash 404 |
| Integration | `LeaveWorkflowIntegrationTest` — manager vs HR paths |

Keep parity: same scenarios green on `v1-boot-2.7-java-11` tag and on `main` after upgrade.