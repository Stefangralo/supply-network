package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.application.port.driven.ProductFormatRepository;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class ProductFormatPersistenceAdapter implements ProductFormatRepository {

    private final ProductFormatJpaRepository jpa;
    private final ProductFormatEntityMapper mapper;

    @Override
    public List<ProductFormat> findByProduct(long productId) {
        return jpa.findByProductIdOrderByBaseUnitsAscCodeAsc(productId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ProductFormat> findById(long productId, long id) {
        return jpa.findByIdAndProductId(id, productId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(long productId, Code code) {
        return jpa.existsByProductIdAndCode(productId, code.value());
    }

    @Override
    public boolean existsByGtin(Gtin gtin) {
        return jpa.existsByGtin(gtin.value());
    }

    @Override
    public ProductFormat save(ProductFormat format) {
        ProductFormatEntity entity = format.id() == null
                ? new ProductFormatEntity()
                : jpa.findById(format.id()).orElseThrow();
        mapper.copy(format, entity);
        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
