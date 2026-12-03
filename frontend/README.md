# LaesaGo Frontend

The frontend is a React + TypeScript application built with Vite. It provides the public landing page, catalogue filters, pagination, offer details, and a guest callback form. The form requires [SMTP configuration](../backend/README.md#callback-email) on the backend.

## Prerequisites

- Node.js 20.19+ or 22.12+
- The backend running locally for API-backed catalogue content

## Run locally

From the repository root:

```sh
cd frontend
npm ci --ignore-scripts
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend at `http://localhost:8080`; start the backend using the [backend guide](../backend/README.md#run-locally).

The container serves the built app directly and reads its API origin from `API_BASE_URL` at startup. The GHCR demo sets it to `http://localhost:8080`; the Spring Boot `local` profile allows CORS from the local frontend origins.

## Checks

```sh
npm run lint
npm run build
npm test
npm run test:coverage
```

The coverage command writes an LCOV report to `coverage/lcov.info` and enforces a minimum of 80% line coverage. Generated build and coverage files are ignored by Git.

The frontend is not yet connected to leasing calculations, sign-in, or customer and staff workflows.
