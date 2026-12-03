# LaesaGo

LaesaGo is a leasing marketplace with a React + TypeScript frontend and a Spring Boot API for offer discovery, favorites, lease applications, and application review.

## Project documentation

- [Backend setup, API, and tests](backend/README.md)
- [Frontend setup, development, and tests](frontend/README.md)
- [Python affordability calculation and tests](scoring/README.md)

## Local development

Run the backend and frontend in separate terminals. The component READMEs contain prerequisites and step-by-step instructions:

1. Start the backend using the [backend guide](backend/README.md#run-locally).
2. Start the frontend using the [frontend guide](frontend/README.md#run-locally).

## Docker demo

The root `compose.yaml` runs the latest GHCR backend and frontend images with PostgreSQL 18. Compose always pulls the `:latest` images:

```sh
docker compose up -d
```

Open the frontend at `http://localhost:5173`. The backend and Swagger UI are available at `http://localhost:8080` and `http://localhost:8080/swagger-ui/index.html`. Demo accounts use the password `change-me` by default; override it with `LAESAGO_DEMO_PASSWORD` in the environment. Stop the demo with `docker compose down`; the database volume is retained.

## CI and container images

GitHub Actions runs frontend, backend, and scoring checks independently. A dedicated workflow analyzes frontend and backend together for SonarQube, so their coverage reports are evaluated in one analysis. The component workflows reuse `.github/workflows/publish-container.yml` for image publishing.

Successful pushes to `main` publish these GHCR images with `latest` and commit-SHA tags:

- Backend: `ghcr.io/kavalinaq/leasago-diploma`, built with Spring Boot Buildpacks.
- Frontend: `ghcr.io/kavalinaq/leasago-diploma-frontend`, served by a small Node.js static server.
- The scoring image at `ghcr.io/kavalinaq/leasago-diploma-scoring` runs on demand through [Docker Compose](scoring/README.md#run-the-published-image-with-compose).
