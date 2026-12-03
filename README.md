# LaesaGo

Leasing marketplace with a React + TypeScript frontend and a Spring Boot API for offer discovery, favorites, lease applications, and application review.

## Run locally

Requires JDK 25, Docker Compose, and Node.js 20.19+ or 22.12+. Run the backend and frontend in separate terminals.

In terminal 1, start the demo backend from the repository root:

```sh
cd backend
LAESAGO_DEMO_PASSWORD='change-me' ./gradlew bootRun --args='--spring.profiles.active=demo'
```

Spring Boot starts the PostgreSQL 18 service in `backend/compose.yaml` and seeds demo offers. The API listens at `http://localhost:8080`; check `http://localhost:8080/actuator/health`.

In terminal 2, start the frontend from the repository root:

```sh
cd frontend
npm ci --ignore-scripts
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend at `http://localhost:8080`. The frontend currently includes the public landing page, catalogue filters, and offer details; leasing calculations, sign-in, and customer/staff workflows are not connected yet.

## API

Public offer browsing is available at `GET /api/offers` and `GET /api/offers/{id}`. Seller offers, favorites, lease applications, and staff review are under `/api/me/offers`, `/api/me/favorites`, `/api/me/applications`, and `/api/staff/applications`; these require authentication.

### Demo accounts and API docs

Swagger UI is at `http://localhost:8080/swagger-ui/index.html`. Demo accounts are `demo-seller`, `demo-buyer`, `demo-manager`, and `demo-risk`; they share the password set in the backend startup command. The demo server binds to localhost.

## Build and tests

Backend:

```sh
cd backend
./gradlew build
```

Dependencies are locked in `backend/gradle.lockfile`. After changing dependency declarations, regenerate it with `./gradlew dependencies --write-locks`.

Frontend:

```sh
cd frontend
npm ci --ignore-scripts
npm run lint
npm run build
npm run test:coverage
```

GitHub Actions runs the frontend checks when `frontend/` or its workflow changes; the backend workflow runs independently for `backend/` changes.

## Container image

CI publishes separate backend and frontend images to GHCR on successful pushes to `main`, tagged `latest` and with the commit SHA:

- Backend: `ghcr.io/kavalinaq/leasago-diploma`, built with Spring Boot Buildpacks.
- Frontend: `ghcr.io/kavalinaq/leasago-diploma-frontend`, built as a static site served by an unprivileged Nginx container.

Both workflows call `.github/workflows/publish-container.yml` for image building, GHCR login, tagging, and publishing.
