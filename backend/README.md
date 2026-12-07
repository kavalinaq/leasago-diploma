# LaesaGo Backend

The Spring Boot API uses JDK 25 and PostgreSQL. Flyway applies migrations in `src/main/resources/db/migration/` and Hibernate validates the schema.

## Run locally

Start Docker, then run these commands from the repository root.

```sh
cd backend
./gradlew bootRun --args='--spring.profiles.active=local --spring.docker.compose.enabled=true'
```

Spring Boot starts PostgreSQL 18 from `backend/compose.yaml` and discovers its published port. Check [Actuator health](http://localhost:8080/actuator/health). The [local walkthrough](../docs/local-api.md) shows how to load sample data and sign in.

## Sign-in configuration

Supply a `laesago.auth.password-hashes` map through external Spring configuration. Keys must match existing `Users.msi_id` values. Store only BCrypt hashes, and assign roles in PostgreSQL. With an empty map, the API serves public requests and rejects password sign-in.

The `local` profile enables Swagger and localhost CORS for development. Deploy the application with an external database and HTTPS, keeping credentials in the deployment's secret configuration.

## Callback email

Set `LAESAGO_CONTACT_FROM` to an authorized sender and `LAESAGO_CONTACT_TO` to the manager mailbox. Set `SPRING_MAIL_HOST` and `SPRING_MAIL_PORT` for the relay. Supply `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` and the relay's TLS settings when required. Use an SMTP capture server for local testing.

Export the settings before `bootRun` or use the ignored root `.env.smtp` file for the published demo. The API returns `503` when delivery is unconfigured or fails.

## Checks

Run these commands from `backend/`. Docker is required for the PostgreSQL Testcontainers tests.

| Command | Purpose |
| --- | --- |
| `./gradlew build` | Check formatting, run tests and build the jar. |
| `./gradlew test --tests '*OfferApiTests'` | Run one test class. |
| `./gradlew spotlessApply` | Format Java sources. |
| `./gradlew dependencies --write-locks` | Refresh the lockfile after dependency changes. |
