# Semantic Caching & Rate-Limiting LLM Gateway

The Kotlin/Spring Boot gateway demonstrating tenant authentication, RPM and daily-budget caps, semantic cache lookup, deterministic primary/fallback routing, cost accounting, and aggregate analytics.

## Architecture flow

```text
Client -> X-API-Key Auth & Limits -> Semantic Cache -> Primary/Fallback Router -> Cost & Metrics
                                  \-> Cache HIT
                                  \-> Cache MISS -> LLM Provider -> Store in Cache
```

## Tech stack

| Area | Technology |
|---|---|
| Language/runtime | Kotlin 2.4, Java 21 |
| Framework | Spring Boot 4.2.1 |
| Persistence | Spring Data JPA, PostgreSQL 16 |
| Schema management | Flyway |
| Validation | Jakarta Validation |
| API docs | Springdoc OpenAPI 3.3.1 / Swagger UI |
| Build | Gradle Kotlin DSL |
| Tests | JUnit 5, Mockito |
| CI | GitHub Actions |

## Quick start

1. Start PostgreSQL:

```powershell
docker compose up -d
```

2. Run the application:

```powershell
.\gradlew.bat bootRun
```

3. Open Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

The datasource is `jdbc:postgresql://localhost:5438/llm_gateway` with user/password `postgres`.

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/tenants` | Create tenant and API key |
| GET | `/api/v1/tenants` | List tenants |
| GET | `/api/v1/tenants/{tenantId}` | Get tenant |
| PATCH | `/api/v1/tenants/{tenantId}/status` | Activate/deactivate tenant |
| POST | `/api/v1/chat/completions` | Generate completion with cache/routing/accounting |
| GET | `/api/v1/metrics` | Aggregate gateway analytics |

## Windows `curl.exe` examples

Create a tenant:

```powershell
curl.exe -X POST "http://localhost:8080/api/v1/tenants" -H "Content-Type: application/json" -d '{\"name\":\"demo\",\"rpmLimit\":60,\"dailyBudgetUsd\":5.00}'
```

Copy the returned `apiKey`, then use it below:

```powershell
$key = "gw_REPLACE_ME"
```

Cache miss:

```powershell
curl.exe -X POST "http://localhost:8080/api/v1/chat/completions" -H "Content-Type: application/json" -H "X-API-Key: $key" -d '{\"prompt\":\"Explain semantic caching\",\"bypassCache\":false}'
```

Cache hit (same semantic prompt):

```powershell
curl.exe -X POST "http://localhost:8080/api/v1/chat/completions" -H "Content-Type: application/json" -H "X-API-Key: $key" -d '{\"prompt\":\"Explain semantic cache\",\"bypassCache\":false}'
```

Fallback demo:

```powershell
curl.exe -X POST "http://localhost:8080/api/v1/chat/completions" -H "Content-Type: application/json" -H "X-API-Key: $key" -d '{\"prompt\":\"[simulate-429] explain fallback routing\",\"bypassCache\":true}'
```

Metrics:

```powershell
curl.exe "http://localhost:8080/api/v1/metrics"
```

## Tests

```powershell
.\gradlew.bat test
.\gradlew.bat build -x test
```

The unit tests use JUnit 5 and Mockito and require no Docker database.
