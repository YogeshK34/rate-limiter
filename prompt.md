Let's build a small, custom Spring Boot 3 REST API called `PulseGate` (using Java 17/21, Maven, and PostgreSQL) step-by-step. Start by creating the project structure, `pom.xml`, `application.yml`, and `docker-compose.yml` only—do not generate all Java files at once.

After I confirm, we'll build these three modules one by one:
1. Client quota management (`TenantQuota` entity, DTO records, repository, service, and CRUD controller under `/api/v1/quotas`).
2. A custom thread-safe token bucket algorithm in `QuotaBucket.java` using `synchronized` refill logic + a `ConcurrentHashMap` registry, exposed via `GET /api/v1/gate/verify` using the `X-Client-Key` header.
3. Traffic audit logging (`GateEvent` entity + `GET /api/v1/events/{tenantId}`).

Use custom naming (`TenantQuota`, `QuotaBucket`, `GateEvent`) instead of generic `RateLimiter` / `TokenBucket` templates, and write concise, original implementations with no unnecessary comments.
