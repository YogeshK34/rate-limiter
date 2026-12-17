# PulseGate

PulseGate is a Spring Boot 3 REST API for tenant API quota management, thread-safe token bucket verification, and traffic audit logging backed by PostgreSQL.

## How the Token Bucket Works

- Each active tenant is identified by an `X-Client-Key` header and backed by a `QuotaBucket` stored in a `ConcurrentHashMap<String, QuotaBucket>` inside `GateRegistryService`.
- `QuotaBucket` refills tokens lazily on access using `System.nanoTime()` elapsed time multiplied by `refillPerSecond`, capped at `bucketCapacity`.
- Token checks and limit updates synchronize on the bucket instance so concurrent requests cannot overspend capacity, and every allowed or blocked decision is recorded as a `GateEvent`.

## Quick Start

Start PostgreSQL:

```bash
docker compose up -d
```

Run the application:

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

## Sample Requests

1. Create a tenant quota (`bucketCapacity: 3`, `refillPerSecond: 0.5`):

```bash
curl -i -X POST http://localhost:8080/api/v1/quotas \
  -H "Content-Type: application/json" \
  -d '{
    "clientKey": "acme-prod-key",
    "tenantName": "Acme Corp",
    "bucketCapacity": 3,
    "refillPerSecond": 0.5,
    "enabled": true
  }'
```

2. Hit `/api/v1/gate/verify` until `429 Too Many Requests`:

```bash
for i in 1 2 3 4; do
  curl -i -H "X-Client-Key: acme-prod-key" http://localhost:8080/api/v1/gate/verify
  echo ""
done
```

3. Inspect recorded audit events for the client key:

```bash
curl -s http://localhost:8080/api/v1/events/acme-prod-key
```
# rate-limiter
