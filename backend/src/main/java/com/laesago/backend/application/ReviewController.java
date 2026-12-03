package com.laesago.backend.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff/applications")
class ReviewController {
  private final ApplicationReviewService service;

  ReviewController(ApplicationReviewService service) {
    this.service = service;
  }

  record Transition(@NotNull LeaseApplication.Status status, @NotBlank String reason) {}

  @GetMapping
  List<LeaseApplication.View> queue(Principal caller) {
    return service.queue(caller);
  }

  @PatchMapping("/{id}/status")
  LeaseApplication.View change(
      Principal caller, @PathVariable long id, @Valid @RequestBody Transition transition) {
    return service.change(caller, id, transition.status(), transition.reason());
  }
}
