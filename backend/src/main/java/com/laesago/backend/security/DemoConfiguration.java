package com.laesago.backend.security;

import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration(proxyBeanMethods = false)
@Profile("demo")
class DemoConfiguration {
  @Bean
  UserDetailsService demoUsers(@Value("${laesago.demo.password}") String password) {
    if (password.isBlank())
      throw new IllegalArgumentException("Set LAESAGO_DEMO_PASSWORD for the demo profile");
    var encoded = "{bcrypt}" + new BCryptPasswordEncoder().encode(password);
    var users = new InMemoryUserDetailsManager();
    for (var name : List.of("demo-seller", "demo-buyer", "demo-manager", "demo-risk")) {
      users.createUser(User.withUsername(name).password(encoded).roles("DEMO").build());
    }
    return users;
  }

  @Bean
  ApplicationRunner seedDemo(DataSource db) {
    return args ->
        new ResourceDatabasePopulator(new ClassPathResource("demo/accounts-and-offers.sql"))
            .execute(db);
  }
}
