package com.laesago.backend.security;

import static org.springframework.security.config.Customizer.withDefaults;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {
  private static final String CONTACT_REQUESTS = "/api/contact-requests";

  @Bean
  @Profile("!demo")
  UserDetailsService accountsWithoutLocalPasswords() {
    return new InMemoryUserDetailsManager();
  }

  @Bean
  SecurityFilterChain applicationSecurity(HttpSecurity http) {
    return http.cors(withDefaults())
        .csrf(csrf -> csrf.spa())
        .authorizeHttpRequests(auth ->
            auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers(HttpMethod.POST, CONTACT_REQUESTS)
                .permitAll()
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/offers",
                    "/api/offers/{id}",
                    "/api/csrf",
                    CONTACT_REQUESTS + "/csrf",
                    "/actuator/health",
                    "/actuator/health/**")
                .permitAll()
                .anyRequest()
                .authenticated())
        .httpBasic(withDefaults())
        .formLogin(withDefaults())
        .build();
  }
}
