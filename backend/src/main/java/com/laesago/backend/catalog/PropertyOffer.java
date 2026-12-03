package com.laesago.backend.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "\"PropertyOffers\"")
@Immutable
@SQLRestriction("status = 'active'")
class PropertyOffer {
  @Id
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

  OfferResponse toResponse() {
    return new OfferResponse(id, title, category, brand, model, description, price, imageUrl);
  }
}
