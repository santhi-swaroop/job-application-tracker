# Job Application Tracker API

A REST API built with **Spring Boot 4.1.0**, **MySQL**, and **Redis** to track job applications through the entire hiring pipeline.

## Architecture

```
Client → REST API (Spring Boot)
              ↓
     ┌────────┴────────┐
     │                 │
  MySQL            Redis Cache
(persistent        (dashboard stats
  storage)          5 min TTL,
                  application
                   10 min TTL)
```

## Features

- ✅ Full CRUD for job applications
- ✅ Filter by status (APPLIED, INTERVIEW, OFFER, REJECTED, etc.)
- ✅ Search by company name (paginated)
- ✅ Dashboard stats with **Redis caching** (5-minute TTL)
- ✅ Cache eviction on every write operation
- ✅ Input validation with meaningful error messages
- ✅ Global exception handling
- ✅ Swagger UI for API exploration
- ✅ Docker + Docker Compose for one-command setup

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 4.1.0, Spring MVC |
| Language | Java 17 |
| Database | MySQL 8 + Spring Data JPA |
| Cache | Redis 7 (Spring Cache abstraction) |
| Auth | (extendable — JWT ready) |
| Docs | SpringDoc OpenAPI 3.0.3 / Swagger UI |
| Build | Maven Wrapper (Apache Maven 3.9.16) |
| Container | Docker, Docker Compose |

## Running Locally

### Option 1 — Docker Compose (Recommended)
```bash
git clone https://github.com/santhi-swaroop/job-application-tracker.git
cd job-application-tracker
docker compose up --build
```
App runs at: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option 2 — Run without Docker
Prerequisites: Java 17, MySQL 8, Redis 7

```bash
# Start MySQL and Redis locally, then:
./mvnw clean install
./mvnw spring-boot:run
```

### Running Tests

```bash
./mvnw test
```

Tests use an **H2 in-memory database** from `src/test/resources/application.yaml`, so they do not require local MySQL or Redis.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/applications` | Add new application |
| `GET` | `/api/v1/applications` | List all (paginated) |
| `GET` | `/api/v1/applications/{id}` | Get by ID (Redis cached) |
| `GET` | `/api/v1/applications/status/{status}` | Filter by status |
| `GET` | `/api/v1/applications/search?company=Google` | Search by company |
| `PUT` | `/api/v1/applications/{id}` | Update application |
| `DELETE` | `/api/v1/applications/{id}` | Delete application |
| `GET` | `/api/v1/dashboard/stats` | Dashboard stats (Redis cached, 5 min TTL) |

## Application Statuses
`WISHLIST` → `APPLIED` → `PHONE_SCREEN` → `INTERVIEW` → `OFFER` / `REJECTED` / `WITHDRAWN`

## Redis Caching Strategy

- `dashboardStats` cache: TTL **5 minutes** — expensive aggregation query
- `applications` cache: TTL **10 minutes** — individual application lookups
- Cache is **evicted on every write** (create, update, delete) via `@CacheEvict`

## Sample Request

```json
POST /api/v1/applications
{
  "companyName": "Google",
  "jobTitle": "Senior Software Engineer",
  "jobUrl": "https://careers.google.com/jobs/123",
  "status": "APPLIED",
  "appliedDate": "2026-06-22",
  "location": "Bangalore, India",
  "salaryRange": "30-40 LPA",
  "notes": "Referred by a friend"
}
```