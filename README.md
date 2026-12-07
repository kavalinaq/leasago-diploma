# LaesaGo

LaesaGo is a leasing marketplace coursework project. The browser demo covers the public catalogue, callback form, demo sign-in and saved offers. The API also supports seller offers, lease applications and initial staff review. The Python affordability calculator runs as a standalone job.

## Docker demo

Start the published backend and frontend with PostgreSQL 18 from the repository root.

```sh
docker compose up -d
```

Open [the frontend](http://localhost:5173) or [Swagger UI](http://localhost:8080/swagger-ui/index.html). Demo accounts share the default local password `change-me`. Set `LAESAGO_DEMO_PASSWORD` to choose another. `docker compose down` stops the demo and preserves the PostgreSQL volume.

## Development

- [Spring Boot API setup and checks](backend/README.md)
- [React frontend setup and checks](frontend/README.md)
- [Python scoring setup and Compose usage](scoring/README.md)
- [Demo API walkthrough](docs/local-api.md) and [database design](docs/database-design.md)

## CI and container images

GitHub Actions uses path filters for component checks. The combined SonarCloud analysis consumes Java, TypeScript and Python coverage.

Successful component runs on `main` publish commit-SHA and `latest` tags to GHCR.

| Component | Image |
| --- | --- |
| Backend | `ghcr.io/kavalinaq/leasago-diploma` |
| Frontend | `ghcr.io/kavalinaq/leasago-diploma-frontend` |
| Scoring | `ghcr.io/kavalinaq/leasago-diploma-scoring` |
