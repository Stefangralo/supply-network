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

    @Override
    public List<ProductFormat> findByProduct(long productId) {
        return jpa.findByProductIdOrderByBaseUnitsAscCodeAsc(productId).stream()
                .map(ProductFormatPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<ProductFormat> findById(long productId, long id) {
        return jpa.findByIdAndProductId(id, productId).map(ProductFormatPersistenceAdapter::toDomain);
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
        entity.setProductId(format.productId());
        entity.setCode(format.code().value());
        entity.setPackaging(format.packaging());
        entity.setBaseUnits(format.baseUnits());
        entity.setGtin(format.gtin() == null ? null : format.gtin().value());
        entity.setActive(format.active());
        return toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    private static ProductFormat toDomain(ProductFormatEntity entity) {
        return new ProductFormat(
                entity.getId(),
                entity.getProductId(),
                new Code(entity.getCode()),
                entity.getPackaging(),
                entity.getBaseUnits(),
                entity.getGtin() == null ? null : new Gtin(entity.getGtin()),
                entity.isActive());
    }
}
