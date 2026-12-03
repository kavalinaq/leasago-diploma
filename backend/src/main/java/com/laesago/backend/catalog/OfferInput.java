package com.laesago.backend.catalog;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

record OfferInput(
    @NotBlank @Size(max = 255) String title,
    @Size(max = 100) String category,
    @Size(max = 100) String brand,
    @Size(max = 100) String model,
    String description,
    @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal price,
    @Size(max = 500) String imageUrl) {}
