package com.laesago.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LaesaGoApplicationTests {
  @Autowired JdbcTemplate db;
  @Autowired UserDetailsService users;

  @Test
  void defaultStartupHasNoSampleDataOrCredentials() {
    assertThat(db.queryForObject("select count(*) from \"Users\"", Long.class)).isZero();
    assertThat(db.queryForObject("select count(*) from \"PropertyOffers\"", Long.class)).isZero();
    assertThatThrownBy(() -> users.loadUserByUsername("demo-buyer"))
        .isInstanceOf(UsernameNotFoundException.class);
  }
}
