package com.supplynet.product.adapter.driven.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductFormatJpaRepository extends JpaRepository<ProductFormatEntity, Long> {

    List<ProductFormatEntity> findByProductIdOrderByBaseUnitsAscCodeAsc(long productId);

    Optional<ProductFormatEntity> findByIdAndProductId(long id, long productId);

    boolean existsByProductIdAndCode(long productId, String code);

    boolean existsByGtin(String gtin);

    List<ProductFormatEntity> findByProductIdIn(Collection<Long> productIds);

    List<ProductFormatEntity> findByGtinIn(Collection<String> gtins);
}
