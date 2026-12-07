package com.laesago.backend.security;

import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(PasswordAuthenticationConfiguration.AccountPasswords.class)
class PasswordAuthenticationConfiguration {
  private static final Pattern BCRYPT =
      Pattern.compile("\\$2[aby]\\$(0[4-9]|[12][0-9]|3[01])\\$[./A-Za-z0-9]{53}");

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService passwordAccounts(AccountPasswords configured) {
    var users = new InMemoryUserDetailsManager();
    configured
        .passwordHashes()
        .forEach((username, hash) -> {
          if (username.isBlank() || !BCRYPT.matcher(hash).matches()) {
            throw new IllegalArgumentException(
                "Account passwords must be configured as BCrypt hashes");
          }
          users.createUser(
              User.withUsername(username).password(hash).authorities("ACCOUNT").build());
        });
    return users;
  }

  @ConfigurationProperties("laesago.auth")
  record AccountPasswords(Map<String, String> passwordHashes) {
    AccountPasswords {
      passwordHashes = passwordHashes == null ? Map.of() : Map.copyOf(passwordHashes);
    }
  }
}
