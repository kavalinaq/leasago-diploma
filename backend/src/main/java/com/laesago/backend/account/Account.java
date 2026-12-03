package com.laesago.backend.account;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "\"Users\"")
public class Account {
  @Id
  @Column(name = "user_id")
  private Long id;

  private String msiId;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(columnDefinition = "user_role")
  private Role role;

  private Boolean isBlocked;

  public enum Role {
    Client,
    Manager,
    RiskManager,
    ContractSpecialist,
    Administration
  }

  public long id() {
    return id;
  }

  public Role role() {
    return role;
  }

  boolean enabled() {
    return Boolean.FALSE.equals(isBlocked);
  }
}
