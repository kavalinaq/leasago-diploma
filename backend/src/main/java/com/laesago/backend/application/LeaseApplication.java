package com.laesago.backend.application;

import com.laesago.backend.account.Account;
import com.laesago.backend.catalog.PropertyOffer;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "\"LeaseApplications\"")
class LeaseApplication {
  @Id
  @Column(name = "application_id")
  @SequenceGenerator(name = "application_ids", sequenceName = "workflow_id_seq", allocationSize = 1)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "application_ids")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private Account applicant;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "offer_id")
  private PropertyOffer offer;

  private String applicationNumber;
  private Integer leaseTerm;
  private BigDecimal initialPayment;
  private BigDecimal monthlyIncome;
  private BigDecimal monthlyExpenses;
  private String creditHistory;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(columnDefinition = "application_status")
  private Status status;

  private LocalDateTime submittedAt;

  enum Status {
    Submitted,
    UnderReview,
    DocumentsRequired,
    Scoring,
    Approved,
    Rejected,
    Completed
  }

  protected LeaseApplication() {}

  LeaseApplication(Account applicant, PropertyOffer offer, ApplicationInput input) {
    this.applicant = applicant;
    this.offer = offer;
    leaseTerm = input.leaseTerm();
    initialPayment = input.initialPayment();
    monthlyIncome = input.monthlyIncome();
    monthlyExpenses = input.monthlyExpenses();
    creditHistory = input.creditHistory();
    status = Status.Submitted;
    submittedAt = LocalDateTime.now();
  }

  @PrePersist
  void assignNumber() {
    applicationNumber = "LG-" + id;
  }

  record View(
      long id,
      String applicationNumber,
      Long offerId,
      Integer leaseTerm,
      BigDecimal initialPayment,
      BigDecimal monthlyIncome,
      BigDecimal monthlyExpenses,
      String creditHistory,
      Status status,
      LocalDateTime submittedAt) {}

  View view() {
    return new View(
        id,
        applicationNumber,
        offer == null ? null : offer.getId(),
        leaseTerm,
        initialPayment,
        monthlyIncome,
        monthlyExpenses,
        creditHistory,
        status,
        submittedAt);
  }

  Status status() {
    return status;
  }

  void transition(Status target) {
    status = target;
  }
}
