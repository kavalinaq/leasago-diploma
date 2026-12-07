package com.laesago.backend.security;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration(proxyBeanMethods = false)
@Profile("demo")
class DemoSessionSecurity {
  private static final String SESSION = "/api/session";
  private static final String LOGOUT = SESSION + "/logout";

  @Bean
  @Order(1)
  SecurityFilterChain demoSessionApi(HttpSecurity http) {
    return http.securityMatcher(SESSION, LOGOUT)
        .cors(withDefaults())
        .csrf(csrf -> csrf.spa())
        .requestCache(cache -> cache.disable())
        .exceptionHandling(errors ->
            errors.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .authorizeHttpRequests(auth ->
            auth.requestMatchers(HttpMethod.POST, SESSION).permitAll().anyRequest().authenticated())
        .formLogin(login ->
            login
                .loginProcessingUrl(SESSION)
                .successHandler((request, response, authentication) ->
                    response.setStatus(HttpStatus.NO_CONTENT.value()))
                .failureHandler((request, response, failure) ->
                    response.setStatus(HttpStatus.UNAUTHORIZED.value())))
        .logout(logout ->
            logout
                .logoutUrl(LOGOUT)
                .logoutSuccessHandler(
                    new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
        .build();
  }
}
