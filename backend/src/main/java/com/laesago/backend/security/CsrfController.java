package com.laesago.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CsrfController {
  @GetMapping({"/api/csrf", "/api/contact-requests/csrf"})
  ResponseEntity<CsrfHeader> csrf(HttpServletRequest request) {
    // The SPA handler expects the unmasked token in the request header.
    var deferred = (DeferredCsrfToken) request.getAttribute(DeferredCsrfToken.class.getName());
    var token = deferred.get();
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(new CsrfHeader(token.getHeaderName(), token.getToken()));
  }

  record CsrfHeader(String headerName, String token) {}
}
