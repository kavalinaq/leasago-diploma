package com.laesago.backend.application;

import com.laesago.backend.account.*;
import com.laesago.backend.catalog.*;
import java.security.Principal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class ApplicationService {
  private final ApplicationRepository applications;
  private final OfferRepository offers;
  private final CurrentAccount accounts;

  ApplicationService(
      ApplicationRepository applications, OfferRepository offers, CurrentAccount accounts) {
    this.applications = applications;
    this.offers = offers;
    this.accounts = accounts;
  }

  LeaseApplication.View submit(Principal caller, ApplicationInput input) {
    var account = accounts.require(caller, Account.Role.Client);
    var offer =
        offers
            .lockActive(input.offerId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (input.initialPayment().compareTo(offer.price()) > 0)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Advance exceeds the offer price");
    return applications.save(new LeaseApplication(account, offer, input)).view();
  }

  List<LeaseApplication.View> list(Principal caller) {
    var account = accounts.require(caller, Account.Role.Client);
    return applications.findByApplicantIdOrderByIdDesc(account.id()).stream()
        .map(LeaseApplication::view)
        .toList();
  }

  LeaseApplication.View get(Principal caller, long id) {
    var account = accounts.require(caller, Account.Role.Client);
    return applications
        .findByIdAndApplicantId(id, account.id())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))
        .view();
  }
}
