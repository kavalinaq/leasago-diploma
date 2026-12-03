package com.laesago.backend.catalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/offers")
class OfferController {
  private final OfferRepository offers;

  OfferController(OfferRepository offers) {
    this.offers = offers;
  }

  @GetMapping
  List<OfferResponse> list(
      @RequestParam(required = false) String brand,
      @RequestParam(required = false) String model,
      @RequestParam(required = false) @PositiveOrZero BigDecimal minPrice,
      @RequestParam(required = false) @PositiveOrZero BigDecimal maxPrice,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
    if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minPrice exceeds maxPrice");
    }
    if ((long) page * size > Integer.MAX_VALUE) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page offset is too large");
    }
    return offers.search(brand, model, minPrice, maxPrice, PageRequest.of(page, size)).stream()
        .map(PropertyOffer::toResponse)
        .toList();
  }

  @GetMapping("/{id}")
  OfferResponse get(@PathVariable long id) {
    return offers
        .findActive(id)
        .map(PropertyOffer::toResponse)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }
}
