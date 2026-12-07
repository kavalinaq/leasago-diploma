package com.laesago.backend.account;

import java.security.Principal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SessionController {
  private final CurrentAccount accounts;

  SessionController(CurrentAccount accounts) {
    this.accounts = accounts;
  }

  @GetMapping("/api/session")
  @Transactional
  SessionView session(Principal caller) {
    var account = accounts.require(caller, Account.Role.values());
    return new SessionView(caller.getName(), account.role());
  }

  record SessionView(String username, Account.Role role) {}
}
