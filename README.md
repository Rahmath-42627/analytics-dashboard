# Analytics Dashboard

A real-time **analytics dashboard**: a **Spring Boot** REST API that serves
business metrics, and a lightweight **Chart.js** front-end that renders them as
live KPI cards and interactive charts. The UI polls the API and refreshes on its
own — a single screen the team can watch instead of digging through spreadsheets.

> Portfolio / demo project. The metrics are generated on the server (stable,
> seeded demo data); swap the service methods for real database queries and the
> front-end stays exactly the same.

## Features

- **REST API** exposing summary KPIs, daily revenue and traffic-by-channel
- **KPI cards** — revenue, active users, average rating, conversion rate
- **Line chart** — revenue over the last N days (`?days=` query param)
- **Doughnut chart** — traffic split by acquisition channel
- **Auto-refresh** — the dashboard re-fetches every 10 seconds
- **No build step** — the front-end is a single static HTML file served by Spring Boot

## Architecture

```
Browser (Chart.js)  ──fetch──►  Spring Boot REST API  ──►  metrics (service layer)
        ▲                              /api/v1/metrics/*
        └──────────  static/index.html served by Spring Boot
```

## Tech stack

| Layer     | Technology                         |
| --------- | ---------------------------------- |
| Backend   | Java 17, Spring Boot 3.2 (Spring Web) |
| Frontend  | HTML + Chart.js 4 (via CDN)        |
| Build     | Maven                              |

## API

| Method | Endpoint                          | Description                          |
| ------ | --------------------------------- | ------------------------------------ |
| GET    | `/api/v1/metrics/summary`         | Headline KPIs for the summary cards  |
| GET    | `/api/v1/metrics/revenue?days=14` | Daily revenue series for the line chart |
| GET    | `/api/v1/metrics/channels`        | Traffic share per channel            |

Example:

```bash
curl http://localhost:8080/api/v1/metrics/summary
# {"revenue":128450,"users":3920,"rating":4.7,"conversion":62.0}
```

## Run it

Requires **Java 17+** and **Maven**.

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080> — the dashboard loads and starts refreshing.

## Project structure

```
analytics-dashboard/
├── pom.xml
└── src/main/
    ├── java/dashboard/DashboardApplication.java   # app + REST endpoints
    └── resources/
        ├── application.properties
        └── static/index.html                      # Chart.js dashboard UI
```

## Making it real

Replace the in-memory metric generators in `DashboardApplication` with a service
that queries your database (PostgreSQL, etc.). For true real-time push instead of
polling, add a WebSocket/SSE endpoint and have the front-end subscribe — the chart
rendering code doesn't change.
