from decimal import Decimal, ROUND_DOWN, localcontext
from unittest import TestCase

from scoring.affordability import calculate_affordability


class AffordabilityTests(TestCase):
    def setUp(self) -> None:
        self.amounts = {
            "net_monthly_income": Decimal("4000.00"),
            "monthly_essential_expenses": Decimal("1500.25"),
            "monthly_debt_payments": Decimal("600.00"),
            "proposed_monthly_lease_payment": Decimal("800.50"),
        }

    def test_calculates_current_and_projected_metrics(self) -> None:
        result = calculate_affordability(**self.amounts)

        self.assertEqual(result.current_debt_to_income_percent, Decimal("15"))
        self.assertEqual(result.projected_debt_to_income_percent, Decimal("35.0125"))
        self.assertEqual(result.projected_disposable_cash, Decimal("1099.25"))
        self.assertFalse(result.requires_review)

    def test_preserves_a_shortfall_and_a_debt_ratio_above_one_hundred(self) -> None:
        result = calculate_affordability(
            **{**self.amounts, "net_monthly_income": Decimal("1000")}
        )

        self.assertEqual(result.current_debt_to_income_percent, Decimal("60"))
        self.assertEqual(result.projected_debt_to_income_percent, Decimal("140.05"))
        self.assertEqual(result.projected_disposable_cash, Decimal("-1900.75"))

    def test_missing_income_requires_review_and_leaves_metrics_unknown(self) -> None:
        result = calculate_affordability(**{**self.amounts, "net_monthly_income": None})

        self.assertTrue(result.requires_review)
        self.assertEqual(result.review_reason, "missing_income")
        self.assertIsNone(result.current_debt_to_income_percent)
        self.assertIsNone(result.projected_debt_to_income_percent)
        self.assertIsNone(result.projected_disposable_cash)

    def test_zero_income_requires_review_and_retains_known_cash_shortfall(self) -> None:
        result = calculate_affordability(
            **{**self.amounts, "net_monthly_income": Decimal("0")}
        )

        self.assertTrue(result.requires_review)
        self.assertEqual(result.review_reason, "zero_income")
        self.assertIsNone(result.current_debt_to_income_percent)
        self.assertIsNone(result.projected_debt_to_income_percent)
        self.assertEqual(result.projected_disposable_cash, Decimal("-2900.75"))

    def test_zero_payments_yield_zero_debt_ratios(self) -> None:
        result = calculate_affordability(
            **{
                **self.amounts,
                "monthly_debt_payments": Decimal("0"),
                "proposed_monthly_lease_payment": Decimal("0"),
            }
        )

        self.assertEqual(result.current_debt_to_income_percent, Decimal("0"))
        self.assertEqual(result.projected_debt_to_income_percent, Decimal("0"))
        self.assertEqual(result.projected_disposable_cash, Decimal("2499.75"))

    def test_decimal_context_does_not_change_results_or_lose_cents(self) -> None:
        with localcontext(prec=3, rounding=ROUND_DOWN):
            result = calculate_affordability(
                net_monthly_income=Decimal("3.00"),
                monthly_essential_expenses=Decimal("9999999999.99"),
                monthly_debt_payments=Decimal("0.01"),
                proposed_monthly_lease_payment=Decimal("0.01"),
            )

        self.assertEqual(
            result.current_debt_to_income_percent,
            Decimal("0.3333333333333333333333333333333333"),
        )
        self.assertEqual(result.projected_disposable_cash, Decimal("-9999999997.01"))

    def test_rejects_malformed_or_out_of_range_money(self) -> None:
        invalid_amounts = (
            Decimal("-0.01"),
            Decimal("NaN"),
            Decimal("Infinity"),
            Decimal("0.001"),
            Decimal("10000000000.00"),
        )
        for field in self.amounts:
            for value in invalid_amounts:
                with self.subTest(field=field, value=value):
                    with self.assertRaisesRegex(ValueError, field):
                        calculate_affordability(**{**self.amounts, field: value})

    def test_rejects_float_values_and_missing_obligations(self) -> None:
        for value in (0.1, None):
            with self.subTest(value=value):
                with self.assertRaisesRegex(TypeError, "monthly_debt_payments"):
                    calculate_affordability(
                        **{**self.amounts, "monthly_debt_payments": value}
                    )
