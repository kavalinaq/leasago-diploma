package com.laesago.backend.catalog;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/offers")
class SellerController {
  private final SellerService service;

  SellerController(SellerService service) {
    this.service = service;
  }

  @GetMapping
  List<SellerService.SellerOffer> list(Principal caller) {
    return service.list(caller);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  OfferResponse create(Principal caller, @Valid @RequestBody OfferInput input) {
    return service.create(caller, input);
  }

  @PutMapping("/{id}")
  OfferResponse update(
      Principal caller, @PathVariable long id, @Valid @RequestBody OfferInput input) {
    return service.update(caller, id, input);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void withdraw(Principal caller, @PathVariable long id) {
    service.withdraw(caller, id);
  }
}
