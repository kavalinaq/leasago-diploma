package com.laesago.backend.catalog;

import java.math.BigDecimal;

public record OfferResponse(
    long id,
    String title,
    String category,
    String brand,
    String model,
    String description,
    BigDecimal price,
    String imageUrl) {}
