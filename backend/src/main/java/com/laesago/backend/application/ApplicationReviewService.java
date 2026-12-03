package com.laesago.backend.application;

import com.laesago.backend.account.*;
import com.laesago.backend.application.LeaseApplication.Status;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
class ApplicationReviewService {
  private final ApplicationRepository applications;
  private final CurrentAccount accounts;
  private final JdbcTemplate jdbc;

  ApplicationReviewService(
      ApplicationRepository applications, CurrentAccount accounts, JdbcTemplate jdbc) {
    this.applications = applications;
    this.accounts = accounts;
    this.jdbc = jdbc;
  }

  List<LeaseApplication.View> queue(Principal caller) {
    var staff = accounts.require(caller, Account.Role.Manager, Account.Role.RiskManager);
    var rows =
        staff.role() == Account.Role.Manager
            ? applications.findAllByOrderByIdDesc()
            : applications.findByStatusOrderByIdDesc(Status.Scoring);
    return rows.stream().map(LeaseApplication::view).toList();
  }

  LeaseApplication.View change(Principal caller, long id, Status next, String reason) {
    var staff = accounts.require(caller, Account.Role.Manager, Account.Role.RiskManager);
    var application =
        applications
            .lockById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    var previous = application.status();
    if (staff.role() == Account.Role.RiskManager && previous != Status.Scoring)
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    if (!allowed(staff.role(), previous, next))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Transition unavailable");
    application.transition(next);
    jdbc.update(
        """
        insert into "ApplicationComments" (comment_id,application_id,author_id,text,created_at)
        values (nextval('workflow_id_seq'), ?, ?, ?, current_timestamp)
        """,
        id,
        staff.id(),
        previous + " -> " + next + ": " + reason);
    return application.view();
  }

  private boolean allowed(Account.Role role, Status from, Status to) {
    if (role == Account.Role.RiskManager) return from == Status.Scoring && to == Status.UnderReview;
    if (from == null) return false;
    return switch (from) {
      case Submitted, DocumentsRequired -> to == Status.UnderReview;
      case UnderReview -> to == Status.DocumentsRequired || to == Status.Scoring;
      default -> false;
    };
  }
}
