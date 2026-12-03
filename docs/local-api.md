# Demo API walkthrough

Start the [local API](../backend/README.md#run-locally) or the [published demo](../README.md#docker-demo). Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) and sign in with a demo account and the configured demo password. Swagger UI supplies the CSRF token for writes. Sign out at `/logout` or switch browser profiles to use another account.

## Public endpoints

- `GET /api/offers` accepts `brand`, `model`, `minPrice`, `maxPrice`, `page` and `size`. Pages start at zero and the `X-Has-Next-Page` response header indicates whether more results are available.
- `GET /api/offers/{id}` returns an active offer.
- `GET /api/contact-requests/csrf` prepares the cookie and header token for `POST /api/contact-requests`. Submit the guest's `name` and `phone` as JSON with both. SMTP acceptance returns `204`.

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
