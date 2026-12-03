# Applicant affordability

This standalone Python job implements monthly affordability from coursework §2.6.1. Integration with the Spring application belongs to the risk-review workflow.

- Current debt-to-income is existing monthly debt payments divided by net monthly income, expressed as a percentage.
- Projected debt-to-income applies the same formula after adding the proposed lease payment to current debt payments.
- Projected disposable cash subtracts essential expenses, current debt payments and the proposed payment from net income. Count debt payments separately from essential expenses.

## Run the published image with Compose

Run this example from the repository root.

```sh
docker compose run --rm -T scoring <<'JSON'
{
  "net_monthly_income": 4000.00,
  "monthly_essential_expenses": 1500.25,
  "monthly_debt_payments": 600.00,
  "proposed_monthly_lease_payment": 800.50
}
JSON
```

Both Compose files use the published scoring image. To target the backend Compose project, use `docker compose -f backend/compose.yaml run --rm -T scoring`. Set `LAESAGO_SCORING_IMAGE` to a commit-tagged image to select a version. If the package is private, authenticate Docker to GHCR before pulling.

The job reads one JSON object and writes one result. Send nonnegative amounts in whole cents in the same currency, within the backend's `numeric(12,2)` range. Missing income (`null`) and zero income set `requires_review` with distinct reasons. Missing income leaves all metrics unknown. Zero income leaves both ratios unknown and still produces a cash balance.

Metrics are decimal strings or `null`. Cash preserves cents and ratios use 34 significant digits. Invalid requests write an error to stderr and exit with status 2.

## Develop and test

Run `python3 -m scoring` from the repository root to exercise the same interface. For a local image, use `docker build -t laesago-scoring:local scoring` and pipe a JSON request to `docker run --rm -i laesago-scoring:local`.

```sh
python3 -m unittest discover -s scoring/tests -v
```

Scoring CI tests the built image and both Compose configurations. The [SonarCloud workflow](../.github/workflows/ci-sonarqube.yml) contains the Python coverage commands.
