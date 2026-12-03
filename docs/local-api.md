# Exercise the leasing API locally

Start Docker, use JDK 25, and run these commands from the repository root in zsh. Choose a password for this local run. The demo profile binds to loopback and seeds four fictional accounts and six offers in the Compose database.

```sh
cd backend
read -rs 'LAESAGO_DEMO_PASSWORD?Local demo password: '
export LAESAGO_DEMO_PASSWORD
./gradlew bootRun --args='--spring.profiles.active=demo'
```

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html) and sign in with a demo username and the password you entered. The [OpenAPI document](http://localhost:8080/v3/api-docs) is also available after sign-in. Swagger UI sends the CSRF cookie value in the request header for writes. For another account, sign out at `/logout` or use a separate browser profile.

| Account | Example |
| --- | --- |
| `demo-seller` | Create an offer, update its details and withdraw it using `/api/me/offers`. |
| `demo-buyer` | Browse active offers, save offer `-1` with `PUT /api/me/favorites/-1`, then submit an application. |
| `demo-manager` | Open the staff queue and move a submitted application into review, request documents, or refer it for scoring. |
| `demo-risk` | Open the scoring queue and return a referred application to review with a reason. |

### Submit an application

Send this body to `POST /api/me/applications` as the buyer. It uses the seeded Volvo offer and customer-entered terms. The response includes the application ID, number and submitted status.

```json
{"offerId":-1,"leaseTerm":36,"initialPayment":5000,"monthlyIncome":3000,"monthlyExpenses":800}
```

### Review the submission

As the manager, use its ID in `PATCH /api/staff/applications/{id}/status` with the following body.

```json
{"status":"UnderReview","reason":"Received the customer's application"}
```

Managers can move Submitted or DocumentsRequired to UnderReview, then UnderReview to DocumentsRequired or Scoring. Risk managers can move Scoring to UnderReview. Each successful change writes the actor, transition, reason and time to ApplicationComments in the same transaction. Final decisions are deferred until scoring is implemented.

The default profile serves anonymous catalogue reads. The demo password and sign-in provider apply only to the demo profile. Each startup reuses existing demo records, including withdrawn offers. For independent fixtures and a repeatable workflow check, run `./gradlew clean build` from `backend/`.
