# LaesaGo Backend

The backend is a Java 25 Spring Boot API backed by PostgreSQL. It uses Flyway for schema migrations and Hibernate schema validation.

## Prerequisites

- JDK 25
- Docker with Docker Compose

## Run locally

From the repository root, start PostgreSQL and then the backend with the local and demo profiles:

```sh
docker compose up -d db
cd backend
LAESAGO_DEMO_PASSWORD='change-me' ./gradlew bootRun --args='--spring.profiles.active=local,demo'
```

The local profile disables Spring Boot's Compose lifecycle so running the backend does not also start the GHCR demo services. PostgreSQL 18 uses the persistent `postgres-data` volume. The demo profile seeds a Volvo XC60 offer and creates four accounts that share the password assigned to `LAESAGO_DEMO_PASSWORD`; use a local-only value and do not commit it.

The local profile enables CORS for the Vite development and preview origins. The API listens at `http://localhost:8080`. Check its health at `http://localhost:8080/actuator/health`. Demo mode binds the server to localhost and enables Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

## API

Public offer browsing:

- `GET /api/offers`
- `GET /api/offers/{id}`

Authenticated APIs:

- Seller offers: `/api/me/offers`
- Favorites: `/api/me/favorites`
- Lease applications: `/api/me/applications`
- Staff application review: `/api/staff/applications`

Demo account names are `demo-seller`, `demo-buyer`, `demo-manager`, and `demo-risk`. The frontend currently uses the public offer browsing endpoints.

## Build and tests

```sh
./gradlew build
```

The test suite includes PostgreSQL-backed tests and requires Docker for Testcontainers. To run one test class:

```sh
./gradlew test --tests '*OfferApiTests'
```

Format Java sources with:

```sh
./gradlew spotlessApply
```

Dependencies are pinned in `gradle.lockfile`. After changing dependency declarations, regenerate the lockfile with:

```sh
./gradlew dependencies --write-locks
```

Database migrations live in `src/main/resources/db/migration/`.
