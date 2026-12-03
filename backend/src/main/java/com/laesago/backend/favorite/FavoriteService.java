package com.laesago.backend.favorite;

import com.laesago.backend.account.*;
import com.laesago.backend.catalog.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class FavoriteService {
  private final CurrentAccount accounts;
  private final FavoriteRepository favorites;
  private final OfferRepository offers;

  FavoriteService(CurrentAccount accounts, FavoriteRepository favorites, OfferRepository offers) {
    this.accounts = accounts;
    this.favorites = favorites;
    this.offers = offers;
  }

  List<OfferResponse> list(Principal caller) {
    var owner = accounts.require(caller, Account.Role.Client);
    return favorites.activeOffers(owner.id()).stream().map(PropertyOffer::toResponse).toList();
  }

  void save(Principal caller, long id) {
    var owner = accounts.require(caller, Account.Role.Client);
    var offer =
        offers.lockActive(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (!favorites.existsByOwnerIdAndOfferId(owner.id(), id))
      favorites.save(new Favorite(owner, offer));
  }

  void remove(Principal caller, long id) {
    var owner = accounts.require(caller, Account.Role.Client);
    favorites.deleteByOwnerIdAndOfferId(owner.id(), id);
  }
}
