# LaesaGo

LaesaGo is a leasing marketplace with a React + TypeScript frontend and a Spring Boot API for offer discovery, favorites, lease applications, and application review.

## Project documentation

- [Backend setup, API, and tests](backend/README.md)
- [Frontend setup, development, and tests](frontend/README.md)

## Local development

Run the backend and frontend in separate terminals. The component READMEs contain prerequisites and step-by-step instructions:

1. Start the backend using the [backend guide](backend/README.md#run-locally).
2. Start the frontend using the [frontend guide](frontend/README.md#run-locally).

## CI and container images

GitHub Actions runs frontend and backend checks independently. A dedicated workflow analyzes both components together for SonarQube, so their coverage reports are evaluated in one analysis. The component workflows reuse `.github/workflows/publish-container.yml` for image publishing.

Successful pushes to `main` publish these GHCR images with `latest` and commit-SHA tags:

- Backend: `ghcr.io/kavalinaq/leasago-diploma`, built with Spring Boot Buildpacks.
- Frontend: `ghcr.io/kavalinaq/leasago-diploma-frontend`, served by an unprivileged Nginx container.
