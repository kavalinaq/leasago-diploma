package com.laesago.backend.application;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

record ApplicationInput(
    @NotNull Long offerId,
    @Positive int leaseTerm,
    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal initialPayment,
    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal monthlyIncome,
    @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal monthlyExpenses,
    String creditHistory) {}
