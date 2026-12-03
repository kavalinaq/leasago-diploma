package com.laesago.backend.favorite;

import com.laesago.backend.catalog.PropertyOffer;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface FavoriteRepository extends Repository<Favorite, Long> {
  @Query(
      "select distinct o from Favorite f join f.offer o where f.owner.id=:owner and cast(o.status as string)='active' order by o.id")
  List<PropertyOffer> activeOffers(long owner);

  boolean existsByOwnerIdAndOfferId(long owner, long offer);

  void deleteByOwnerIdAndOfferId(long owner, long offer);

  Favorite save(Favorite favorite);
}
