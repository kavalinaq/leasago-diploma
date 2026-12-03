package com.laesago.backend.contact;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/contact-requests")
class ContactRequestController {
  private final ObjectProvider<MailSender> mailSenders;
  private final String from;
  private final String to;

  ContactRequestController(
      ObjectProvider<MailSender> mailSenders,
      @Value("${laesago.contact.from:}") String from,
      @Value("${laesago.contact.to:}") String to) {
    this.mailSenders = mailSenders;
    this.from = from;
    this.to = to;
  }

  @GetMapping("/csrf")
  ResponseEntity<ContactCsrfToken> csrf(HttpServletRequest request) {
    // The SPA handler expects the unmasked token in the request header.
    var deferred = (DeferredCsrfToken) request.getAttribute(DeferredCsrfToken.class.getName());
    var token = deferred.get();
    return ResponseEntity.ok()
        .cacheControl(CacheControl.noStore())
        .body(new ContactCsrfToken(token.getHeaderName(), token.getToken()));
  }

  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void submit(@Valid @RequestBody ContactRequest input) {
    var sender = mailSenders.getIfAvailable();
    if (sender == null || from.isBlank() || to.isBlank()) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    }

    var message = new SimpleMailMessage();
    message.setFrom(from);
    message.setTo(to);
    message.setSubject("LaesaGo — запрос обратного звонка");
    message.setText("Имя: %s%nТелефон: %s".formatted(input.name().strip(), input.phone()));
    try {
      sender.send(message);
    } catch (MailException failure) {
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  record ContactRequest(
      @NotBlank @Size(max = 100) String name,
      @NotBlank @Pattern(regexp = "\\+?[0-9]{7,15}") String phone) {}

  record ContactCsrfToken(String headerName, String token) {}
}
