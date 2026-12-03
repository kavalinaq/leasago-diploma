"""Monthly affordability metrics from section 2.6.1 of the coursework."""

from dataclasses import dataclass
from decimal import Context, Decimal, ROUND_HALF_EVEN, localcontext
from typing import Literal

_CENT = Decimal("0.01")
_MAX_AMOUNT = Decimal("9999999999.99")
_CALCULATION_CONTEXT = Context(prec=34, rounding=ROUND_HALF_EVEN)


@dataclass(frozen=True, slots=True)
class AffordabilityResult:
    current_debt_to_income_percent: Decimal | None
    projected_debt_to_income_percent: Decimal | None
    projected_disposable_cash: Decimal | None
    review_reason: Literal["missing_income", "zero_income"] | None = None

    @property
    def requires_review(self) -> bool:
        return self.review_reason is not None


def calculate_affordability(
    *,
    net_monthly_income: Decimal | None,
    monthly_essential_expenses: Decimal,
    monthly_debt_payments: Decimal,
    proposed_monthly_lease_payment: Decimal,
) -> AffordabilityResult:
    """Calculate the coursework metrics from amounts in the same currency."""
    with localcontext(_CALCULATION_CONTEXT):
        expenses = _money("monthly_essential_expenses", monthly_essential_expenses)
        debt = _money("monthly_debt_payments", monthly_debt_payments)
        lease = _money("proposed_monthly_lease_payment", proposed_monthly_lease_payment)
        if net_monthly_income is None:
            return AffordabilityResult(None, None, None, review_reason="missing_income")

        income = _money("net_monthly_income", net_monthly_income)
        projected_debt = debt + lease
        disposable_cash = income - expenses - projected_debt
        if income == 0:
            return AffordabilityResult(
                None, None, disposable_cash, review_reason="zero_income"
            )

        return AffordabilityResult(
            current_debt_to_income_percent=debt * 100 / income,
            projected_debt_to_income_percent=projected_debt * 100 / income,
            projected_disposable_cash=disposable_cash,
        )


def _money(name: str, amount: Decimal) -> Decimal:
    if not isinstance(amount, Decimal):
        raise TypeError(f"{name} must be a Decimal")
    if not amount.is_finite() or not 0 <= amount <= _MAX_AMOUNT:
        raise ValueError(f"{name} must be finite and between 0 and {_MAX_AMOUNT}")
    cents = amount.quantize(_CENT)
    if cents != amount:
        raise ValueError(f"{name} must be an exact number of cents")
    return cents
