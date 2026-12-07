package com.laesago.backend.security;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.laesago.backend.security.PasswordAuthenticationConfiguration.AccountPasswords;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PasswordAuthenticationConfigurationTests {
  @Test
  void rejectsPlaintextAndNonBcryptPasswordFormats() {
    var configuration = new PasswordAuthenticationConfiguration();
    for (var invalid : new String[] {"plaintext", "{noop}password"}) {
      var properties = new AccountPasswords(Map.of("account", invalid));
      assertThatThrownBy(() -> configuration.passwordAccounts(properties))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("Account passwords must be configured as BCrypt hashes");
    }
  }
}
