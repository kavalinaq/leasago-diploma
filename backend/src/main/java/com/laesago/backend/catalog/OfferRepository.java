package com.laesago.backend.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface OfferRepository extends Repository<PropertyOffer, Long> {
  Optional<PropertyOffer> findById(long id);

  @Query(
      """
      select o from PropertyOffer o
      where (cast(:brand as string) is null or lower(o.brand) = lower(cast(:brand as string)))
        and (cast(:model as string) is null or lower(o.model) = lower(cast(:model as string)))
        and (cast(:minPrice as bigdecimal) is null or o.price >= :minPrice)
        and (cast(:maxPrice as bigdecimal) is null or o.price <= :maxPrice)
      order by o.id
      """)
  List<PropertyOffer> search(
      String brand, String model, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}
