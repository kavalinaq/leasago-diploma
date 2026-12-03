package com.laesago.backend.application;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me/applications")
class ApplicationController {
  private final ApplicationService service;

  ApplicationController(ApplicationService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  LeaseApplication.View submit(Principal caller, @Valid @RequestBody ApplicationInput input) {
    return service.submit(caller, input);
  }

  @GetMapping
  List<LeaseApplication.View> list(Principal caller) {
    return service.list(caller);
  }

  @GetMapping("/{id}")
  LeaseApplication.View get(Principal caller, @PathVariable long id) {
    return service.get(caller, id);
  }
}
