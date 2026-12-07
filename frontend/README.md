# LaesaGo Frontend

The React and TypeScript frontend provides the public catalogue, guest callback form and saved offers for signed-in customers. The callback form requires [SMTP configuration](../backend/README.md#callback-email).

## Run locally

Use Node.js 24 to match CI. Start the [backend](../backend/README.md#run-locally), then run these commands from the repository root.

```sh
cd frontend
npm ci --ignore-scripts
npm run dev
```

Open [the frontend](http://localhost:5173). Vite proxies `/api` to `http://localhost:8080`. The published frontend instead reads `API_BASE_URL` at startup. The root Compose demo uses the backend `local` profile to allow its frontend origin.

Follow the [local walkthrough](../docs/local-api.md#sample-data-and-accounts) to provision a sample customer. Open **Личный кабинет** to sign in. Use the heart on a catalogue card to save it, then return to the account panel to view or remove it.

## Checks

```sh
npm run lint
npm run build
npm run test:coverage
```

Run `npm test` for tests alone. The coverage command writes `coverage/lcov.info` and enforces 80% line coverage.
