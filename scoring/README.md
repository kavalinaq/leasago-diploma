# Applicant affordability

The module implements the monthly affordability calculations in coursework section 2.6.1 using the Python standard library. The tests run on Python 3.12 and 3.15.

- Current debt-to-income is existing monthly debt payments divided by net monthly income, expressed as a percentage.
- Projected debt-to-income applies the same formula after adding the proposed lease payment to current debt payments.
- Projected disposable cash subtracts essential expenses, current debt payments and the proposed payment from net income. Count debt payments separately from essential expenses.

From the repository root, call the module with `Decimal` amounts in the same currency.

```python
from decimal import Decimal

from scoring.affordability import calculate_affordability

result = calculate_affordability(
    net_monthly_income=Decimal("4000.00"),
    monthly_essential_expenses=Decimal("1500.00"),
    monthly_debt_payments=Decimal("600.00"),
    proposed_monthly_lease_payment=Decimal("800.00"),
)
assert result.current_debt_to_income_percent == Decimal("15")
assert result.projected_debt_to_income_percent == Decimal("35")
assert result.projected_disposable_cash == Decimal("1100.00")
```

Inputs follow the backend's `numeric(12,2)` money range and must be finite, nonnegative amounts in whole cents. Pass `None` if income is missing. Missing income leaves all metrics unknown. A reported zero income leaves the ratios unknown and gives a calculable cash balance. Both cases set `requires_review` and provide a reason. Cash can be negative and a debt-to-income ratio can exceed 100%.

Cash results preserve cents. Ratios use 34 significant decimal digits with half-even rounding. Format them for display in the caller.

## Run in Docker

Build and run the image from the repository root.

```sh
docker build -t laesago-scoring:local scoring
docker run --rm -i --network none --read-only laesago-scoring:local <<'JSON'
{
  "net_monthly_income": 4000.00,
  "monthly_essential_expenses": 1500.25,
  "monthly_debt_payments": 600.00,
  "proposed_monthly_lease_payment": 800.50
}
JSON
```

The container reads one JSON object and exits after writing one result to stdout. Send amounts as JSON numbers and use `null` for missing income. Output amounts and percentages are decimal strings, so JSON parsers can preserve their precision. Invalid requests print an error to stderr and exit with status 2. Run `python3 -m scoring` from the repository root to use the same interface outside Docker.

## Run the published image with Compose

Save a request like the example above as `request.json` and run the scoring service directly.

```sh
docker compose run --rm -T scoring < request.json
```

Both Compose files use `ghcr.io/kavalinaq/leasago-diploma-scoring:latest`. Use `docker compose -f backend/compose.yaml` for the backend Compose project. Set `LAESAGO_SCORING_IMAGE` to a commit-tagged image to run a specific version. Sign in to GHCR before pulling if the package is private.

## Tests

Run the synthetic fixtures from the repository root.

```sh
python3 -m unittest discover -s scoring/tests -v
```

Scoring CI runs this suite inside the built image and checks the entry point through both Compose files. On pushes to `main`, CI publishes that image with commit-SHA and `latest` tags.

The SonarQube workflow runs the Python suite with Coverage.py and imports the Cobertura report. To generate the same report locally, run the following in a Python virtual environment from the repository root.

```sh
python -m pip install --require-hashes --only-binary :all: -r scoring/requirements-ci.txt
export COVERAGE_RCFILE=scoring/.coveragerc
python -m coverage run -m unittest discover -s scoring/tests -v
python -m coverage xml -o scoring/coverage.xml
```
