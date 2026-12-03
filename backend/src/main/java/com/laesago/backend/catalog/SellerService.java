package com.laesago.backend.catalog;

import com.laesago.backend.account.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class SellerService {
  private final OfferRepository offers;
  private final CurrentAccount accounts;

  SellerService(OfferRepository offers, CurrentAccount accounts) {
    this.offers = offers;
    this.accounts = accounts;
  }

  OfferResponse create(Principal caller, OfferInput input) {
    var seller = accounts.require(caller, Account.Role.Client);
    return offers.save(new PropertyOffer(seller, input)).toResponse();
  }

  List<SellerOffer> list(Principal caller) {
    var seller = accounts.require(caller, Account.Role.Client);
    return offers.findBySellerIdOrderById(seller.id()).stream()
        .map(PropertyOffer::sellerView)
        .toList();
  }

  OfferResponse update(Principal caller, long id, OfferInput input) {
    var offer = owned(caller, id);
    offer.update(input);
    return offer.toResponse();
  }

  void withdraw(Principal caller, long id) {
    owned(caller, id).withdraw();
  }

  private PropertyOffer owned(Principal caller, long id) {
    var seller = accounts.require(caller, Account.Role.Client);
    return offers
        .findByIdAndSellerId(id, seller.id())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  record SellerOffer(OfferResponse offer, String status) {}
}
