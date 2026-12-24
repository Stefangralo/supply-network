package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.application.port.driven.ProductFormatRepository;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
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
        return mapper.toDomain(jpa.saveAndFlush(entity));
    }

    @Override
    public List<ProductFormat> findByProducts(Collection<Long> productIds) {
        return jpa.findByProductIdIn(productIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<ProductFormat> findByGtins(Collection<Gtin> gtins) {
        return jpa.findByGtinIn(gtins.stream().map(Gtin::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void saveAll(List<ProductFormat> formats) {
        Map<Long, ProductFormatEntity> stored = jpa
                .findAllById(formats.stream().map(ProductFormat::id).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(ProductFormatEntity::getId, Function.identity()));
        jpa.saveAllAndFlush(formats.stream()
                .map(format -> {
                    ProductFormatEntity entity = format.id() == null
                            ? new ProductFormatEntity()
                            : stored.get(format.id());
                    mapper.copy(format, entity);
                    return entity;
                })
                .toList());
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
