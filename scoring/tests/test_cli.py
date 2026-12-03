import json
import subprocess
import sys
from unittest import TestCase


class AffordabilityCliTests(TestCase):
    def test_reads_json_numbers_and_returns_exact_decimal_strings(self) -> None:
        process = self.run_cli(
            """{
                "net_monthly_income": 4000,
                "monthly_essential_expenses": 1500.25,
                "monthly_debt_payments": 600,
                "proposed_monthly_lease_payment": 800.50
            }"""
        )

        self.assertEqual(process.returncode, 0)
        self.assertEqual(process.stderr, "")
        self.assertEqual(
            json.loads(process.stdout),
            {
                "current_debt_to_income_percent": "15",
                "projected_debt_to_income_percent": "35.0125",
                "projected_disposable_cash": "1099.25",
                "review_reason": None,
                "requires_review": False,
            },
        )

    def test_passes_through_the_manual_review_result(self) -> None:
        process = self.run_cli(
            """{
                "net_monthly_income": null,
                "monthly_essential_expenses": 1500,
                "monthly_debt_payments": 600,
                "proposed_monthly_lease_payment": 800
            }"""
        )

        self.assertEqual(process.returncode, 0)
        payload = json.loads(process.stdout)
        self.assertTrue(payload["requires_review"])
        self.assertEqual(payload["review_reason"], "missing_income")
        self.assertIsNone(payload["projected_disposable_cash"])

    def test_rejects_malformed_requests_without_writing_a_result(self) -> None:
        for request in ("", "[]", '{"net_monthly_income": 0}'):
            with self.subTest(request=request):
                process = self.run_cli(request)

                self.assertEqual(process.returncode, 2)
                self.assertEqual(process.stdout, "")
                self.assertIn("Invalid affordability request:", process.stderr)

    def run_cli(self, request: str) -> subprocess.CompletedProcess[str]:
        return subprocess.run(
            [sys.executable, "-m", "scoring"],
            input=request,
            text=True,
            capture_output=True,
            check=False,
        )
