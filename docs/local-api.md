# Demo API walkthrough

Start the [local API](../backend/README.md#run-locally) or the [published demo](../README.md#docker-demo). Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) and sign in with a demo account and the configured demo password. Swagger UI supplies the CSRF token for writes. Sign out at `/logout` or switch browser profiles to use another account.

## Public endpoints

- `GET /api/offers` accepts `brand`, `model`, `minPrice`, `maxPrice`, `page` and `size`. Pages start at zero and the `X-Has-Next-Page` response header indicates whether more results are available.
- `GET /api/offers/{id}` returns an active offer.
- `GET /api/csrf` prepares the cookie and header token for writes. For `POST /api/contact-requests`, send both with the guest's `name` and `phone` as JSON. SMTP acceptance returns `204`.

## Demo browser session

The `demo` profile accepts URL-encoded `username` and `password` at `POST /api/session`. Send the CSRF cookie and header with the form. A successful login returns `204` and sets a session cookie. `GET /api/session` returns the signed-in username and role or `401` for a guest. Fetch a fresh CSRF token before writing after sign-in. `POST /api/session/logout` ends the session and also requires CSRF.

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
