# LaesaGo

Backend for a property-leasing marketplace, with offer discovery, favorites, lease applications, and application review.

## Run locally

Requires JDK 25 and Docker Compose. From the repository root:

```sh
cd backend
./gradlew bootRun
```

Spring Boot starts the PostgreSQL 18 service in `backend/compose.yaml`. The API listens on `http://localhost:8080`; health is available at `/actuator/health`.

## API

Public offer browsing is available at `GET /api/offers` and `GET /api/offers/{id}`. Seller offers, favorites, lease applications, and staff review are under `/api/me/offers`, `/api/me/favorites`, `/api/me/applications`, and `/api/staff/applications`; these require authentication.

## Demo

The `demo` profile seeds sample offers and enables OpenAPI/Swagger UI. Set a password for the demo accounts before starting:

```sh
SPRING_PROFILES_ACTIVE=demo \
LAESAGO_DEMO_PASSWORD='change-me' \
./gradlew bootRun
```

Swagger UI is at `http://localhost:8080/swagger-ui/index.html`. Demo accounts are `demo-seller`, `demo-buyer`, `demo-manager`, and `demo-risk`; they share the configured password. The demo server binds to localhost.

## Build and tests

```sh
cd backend
./gradlew build
```

Dependencies are locked in `backend/gradle.lockfile`. After changing dependency declarations, regenerate it with `./gradlew dependencies --write-locks`.

## Container image

CI builds with Spring Boot Buildpacks and publishes `ghcr.io/kavalinaq/leasago-diploma` on successful pushes to `main`, tagged `latest` and with the commit SHA. No Dockerfile is needed.
