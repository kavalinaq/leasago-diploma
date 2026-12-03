package com.laesago.backend.favorite;

import com.laesago.backend.catalog.OfferResponse;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/favorites")
class FavoriteController {
  private final FavoriteService service;

  FavoriteController(FavoriteService service) {
    this.service = service;
  }

  @GetMapping
  List<OfferResponse> list(Principal caller) {
    return service.list(caller);
  }

  @PutMapping("/{offerId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void save(Principal caller, @PathVariable long offerId) {
    service.save(caller, offerId);
  }

  @DeleteMapping("/{offerId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void remove(Principal caller, @PathVariable long offerId) {
    service.remove(caller, offerId);
  }
}
