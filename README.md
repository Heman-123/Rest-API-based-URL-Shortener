# REST API Based URL Shortener (Spring Boot + MySQL)

Advanced backend service for generating and managing shortened URLs with fast redirects and analytics.

## Features
- **Short link creation**: `POST /api/v1/links`
- **Redirection**: `GET /r/{code}` (302)
- **Analytics**: `GET /api/v1/analytics/links/{code}` (total clicks + last 30 days)
- **Performance-minded**:
  - Unique index on short code to prevent collisions
  - Cached link resolution (Caffeine) for fast redirects
  - Async click tracking to keep redirect latency low
  - Daily aggregation table for efficient analytics queries
- **DB migrations**: Flyway
- **API docs**: Swagger UI

## Quick Start (Windows)

### Prereqs
- Java 17+
- Maven 3.9+
- Docker Desktop (for MySQL)

### 1) Start MySQL
```powershell
docker compose up -d
```

### 2) Run the app
```powershell
mvn spring-boot:run
```

### 3) Open Swagger UI
- `http://localhost:8080/swagger-ui`

### 4) Run the demo script (creates link → hits redirect → shows analytics)
```powershell
.\demo.ps1
```

## API Examples (curl)

Create short link:
```bash
curl -X POST http://localhost:8080/api/v1/links \
  -H "Content-Type: application/json" \
  -d '{"originalUrl":"https://example.com","createdBy":"resume-demo"}'
```

Redirect:
```bash
curl -I http://localhost:8080/r/<code>
```

Analytics:
```bash
curl http://localhost:8080/api/v1/analytics/links/<code>
```

## Resume bullets (copy/paste)
- Developed a scalable backend service for generating and managing shortened URLs using **Java 17, Spring Boot 3, and MySQL**.
- Implemented **RESTful APIs** for link creation, redirection, and analytics tracking with **Swagger/OpenAPI** documentation.
- Optimized data access using **indexes**, **daily aggregation**, and **cached resolution** to support high-volume redirect traffic.
- Improved response time under concurrent access by handling analytics via **asynchronous event logging** while keeping redirects fast.


