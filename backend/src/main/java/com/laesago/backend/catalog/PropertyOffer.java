package com.laesago.backend.catalog;

import com.laesago.backend.account.Account;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "\"PropertyOffers\"")
public class PropertyOffer {
  @Id
  @SequenceGenerator(name = "offer_ids", sequenceName = "workflow_id_seq", allocationSize = 1)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "offer_ids")
  @Column(name = "offer_id")
  private Long id;

  private String title;
  private String category;
  private String brand;
  private String model;
  private String description;
  private BigDecimal price;

  @Column(name = "image_utr")
  private String imageUrl;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "seller_id")
  private Account seller;

  enum Status {
    active,
    inactive
  }

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(columnDefinition = "offer_status")
  private Status status;

  private LocalDateTime createdAt;

  protected PropertyOffer() {}

  PropertyOffer(Account seller, OfferInput input) {
    this.seller = seller;
    status = Status.active;
    createdAt = LocalDateTime.now();
    update(input);
  }

  void update(OfferInput input) {
    title = input.title();
    category = input.category();
    brand = input.brand();
    model = input.model();
    description = input.description();
    price = input.price();
    imageUrl = input.imageUrl();
  }

  void withdraw() {
    status = Status.inactive;
  }

  public Long getId() {
    return id;
  }

  public BigDecimal price() {
    return price;
  }

  SellerService.SellerOffer sellerView() {
    return new SellerService.SellerOffer(toResponse(), status == null ? null : status.name());
  }

  public OfferResponse toResponse() {
    return new OfferResponse(id, title, category, brand, model, description, price, imageUrl);
  }
}
