package com.laesago.backend.favorite;

import com.laesago.backend.account.Account;
import com.laesago.backend.catalog.PropertyOffer;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "\"Favorites\"")
class Favorite {
  @Id
  @Column(name = "favorite_id")
  @SequenceGenerator(name = "favorite_ids", sequenceName = "workflow_id_seq", allocationSize = 1)
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "favorite_ids")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private Account owner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "offer_id")
  private PropertyOffer offer;

  private LocalDateTime addedAt;

  protected Favorite() {}

  Favorite(Account owner, PropertyOffer offer) {
    this.owner = owner;
    this.offer = offer;
    addedAt = LocalDateTime.now();
  }
}
