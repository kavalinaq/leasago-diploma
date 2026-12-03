package com.laesago.backend.catalog;

import java.math.BigDecimal;

record OfferResponse(
    long id,
    String title,
    String category,
    String brand,
    String model,
    String description,
    BigDecimal price,
    String imageUrl) {}
