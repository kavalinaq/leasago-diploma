# Local API walkthrough

## Sample data and accounts

For a disposable local database, start the [local API](../backend/README.md#run-locally) or the [published demo](../README.md#docker-demo). Once the API is healthy, load the test fixture from the repository root.

```sh
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U laesago -d laesago \
  < backend/src/test/resources/fixtures/accounts-and-offers.sql
```

For the Gradle setup, replace `docker compose exec -T db` with `docker compose -f backend/compose.yaml exec -T postgres`.

Generate a password hash for a sample user with `htpasswd -nBC 12 demo-buyer`. Copy the hash after the colon into external configuration. For root Compose, put the following in the ignored `.env.auth` file, then recreate the backend with `docker compose up -d backend`. For Gradle, export the variable before `bootRun`.

```sh
SPRING_APPLICATION_JSON='{"laesago":{"auth":{"password-hashes":{"demo-buyer":"<BCrypt hash>"}}}}'
```

Repeat with a separate hash for each account you want to use. Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) and sign in with a configured account. Swagger UI supplies the CSRF token for writes.

## Public endpoints

- `GET /api/offers` accepts `brand`, `model`, `minPrice`, `maxPrice`, `page` and `size`. Pages start at zero and the `X-Has-Next-Page` response header indicates whether more results are available.
- `GET /api/offers/{id}` returns an active offer.
- `GET /api/csrf` prepares the cookie and header token for writes. For `POST /api/contact-requests`, send both with the guest's `name` and `phone` as JSON. SMTP acceptance returns `204`.

## Browser session

`POST /api/session` accepts URL-encoded `username` and `password` with the CSRF cookie and header. A successful login returns `204` and sets a session cookie. `GET /api/session` returns the signed-in username and role or `401` for a guest. Fetch a fresh CSRF token before writing after sign-in. `POST /api/session/logout` ends the session and requires CSRF.

## Authenticated workflows

| Account | Example |
| --- | --- |
| `demo-seller` | Create an offer, update its details and withdraw it using `/api/me/offers`. |
| `demo-buyer` | Browse active offers, save offer `-1` with `PUT /api/me/favorites/-1`, then submit an application. |
| `demo-manager` | View `/api/staff/applications`, open review, request documents or refer an application to risk. |
| `demo-risk` | View referred applications in `/api/staff/applications` and return them to review with a reason. |

### Submit and review an application

Send this body to `POST /api/me/applications` as the buyer. It uses the seeded Volvo offer and customer-entered terms. The response includes the application ID, number and submitted status.

```json
{"offerId":-1,"leaseTerm":36,"initialPayment":5000,"monthlyIncome":3000,"monthlyExpenses":800}
```

As the manager, use its ID in `PATCH /api/staff/applications/{id}/status` with the following body.

```json
{"status":"UnderReview","reason":"Received the customer's application"}
```

Managers can move `Submitted` or `DocumentsRequired` to `UnderReview`, then move `UnderReview` to `DocumentsRequired` or `Scoring`. Risk managers can return `Scoring` to `UnderReview`. Each transition records the actor, reason, statuses and time in `ApplicationComments` in the same transaction. Final decisions are deferred until scoring is implemented.
