# LaesaGo Backend

The backend is a Java 25 Spring Boot API backed by PostgreSQL. It uses Flyway for schema migrations and Hibernate schema validation.

## Prerequisites

- JDK 25
- Docker with Docker Compose

## Run locally

Start the demo profile from `backend/`.

```sh
cd backend
LAESAGO_DEMO_PASSWORD='change-me' ./gradlew bootRun --args='--spring.profiles.active=demo'
```

Spring Boot starts PostgreSQL 18 using `backend/compose.yaml` and discovers its published port. The demo profile seeds six catalogue offers and four fictional accounts with the password assigned to `LAESAGO_DEMO_PASSWORD`. Use a local-only password.

The demo API binds to localhost on port 8080 and enables Swagger UI at `http://localhost:8080/swagger-ui/index.html`. Check its health at `http://localhost:8080/actuator/health`. Vite proxies local API calls. The root GHCR demo uses the additional `local` profile for CORS and supplies the database connection directly.

## API

### Public endpoints

- `GET /api/offers` returns the page as a JSON array and exposes `X-Has-Next-Page`.
- `GET /api/offers/{id}`
- `GET /api/contact-requests/csrf` prepares a CSRF cookie and returns its request header name and token.
- `POST /api/contact-requests` accepts a JSON name and phone number with the CSRF cookie and header. It returns `204` after SMTP accepts the request.

### Authenticated endpoints

- Seller offers: `/api/me/offers`
- Favorites: `/api/me/favorites`
- Lease applications: `/api/me/applications`
- Staff application review: `/api/staff/applications`

Demo account names are `demo-seller`, `demo-buyer`, `demo-manager`, and `demo-risk`.

### Callback email

Set `LAESAGO_CONTACT_FROM` to an authorized sender and `LAESAGO_CONTACT_TO` to the manager mailbox. Set `SPRING_MAIL_HOST` and `SPRING_MAIL_PORT` for the relay. Supply `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` and the relay's TLS settings when required. Use an SMTP capture server for local testing.

Export the settings before `bootRun` or put them in the ignored `.env.smtp` file at the repository root for the GHCR demo. The endpoint returns `503` when delivery is unconfigured or fails. Requests go directly to the configured mailbox.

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
