package com.laesago.backend.account;

import java.security.Principal;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class CurrentAccount {
  private final AccountRepository accounts;

  CurrentAccount(AccountRepository accounts) {
    this.accounts = accounts;
  }

  // The caller's transaction holds the account lock through the protected operation.
  public Account require(Principal caller, Account.Role... permitted) {
    return accounts
        .findByMsiId(caller.getName())
        .filter(Account::enabled)
        .filter(account -> account.role() != null && Set.of(permitted).contains(account.role()))
        .orElseThrow(() -> new AccessDeniedException("Account cannot perform this operation"));
  }
}
