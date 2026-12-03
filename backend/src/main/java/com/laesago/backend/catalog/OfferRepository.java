package com.laesago.backend.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface OfferRepository extends Repository<PropertyOffer, Long> {
  @Query("select o from PropertyOffer o where o.id=:id and cast(o.status as string)='active'")
  Optional<PropertyOffer> findActive(long id);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_READ)
  @Query("select o from PropertyOffer o where o.id=:id and cast(o.status as string)='active'")
  Optional<PropertyOffer> lockActive(long id);

  Optional<PropertyOffer> findByIdAndSellerId(long id, long sellerId);

  List<PropertyOffer> findBySellerIdOrderById(long sellerId);

  PropertyOffer save(PropertyOffer offer);

  @Query(
      """
      select o from PropertyOffer o
      where cast(o.status as string)='active' and (cast(:brand as string) is null or lower(o.brand) = lower(cast(:brand as string)))
        and (cast(:model as string) is null or lower(o.model) = lower(cast(:model as string)))
        and (cast(:minPrice as bigdecimal) is null or o.price >= :minPrice)
        and (cast(:maxPrice as bigdecimal) is null or o.price <= :maxPrice)
      order by o.id
      """)
  Slice<PropertyOffer> search(
      String brand, String model, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
}
