package com.laesago.backend.account;

import java.security.Principal;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo")
class DemoSessionController {
  private final CurrentAccount accounts;

  DemoSessionController(CurrentAccount accounts) {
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
