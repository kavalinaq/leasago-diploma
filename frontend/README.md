# LaesaGo Frontend

The React and TypeScript frontend provides the public landing page, catalogue and guest callback form. The form requires [SMTP configuration](../backend/README.md#callback-email).

## Run locally

Use Node.js 24 to match CI. Start the [backend](../backend/README.md#run-locally), then run these commands from the repository root.

```sh
cd frontend
npm ci --ignore-scripts
npm run dev
```

Open [the frontend](http://localhost:5173). Vite proxies `/api` to `http://localhost:8080`. The published frontend instead reads `API_BASE_URL` at startup. The root Compose demo uses the backend `local` profile to allow its frontend origin.

## Checks

```sh
npm run lint
npm run build
npm run test:coverage
```

Run `npm test` for tests alone. The coverage command writes `coverage/lcov.info` and enforces 80% line coverage.
