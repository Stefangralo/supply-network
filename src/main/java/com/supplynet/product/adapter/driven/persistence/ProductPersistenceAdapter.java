package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.domain.Product;
import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class ProductPersistenceAdapter implements ProductRepository {

    private final ProductJpaRepository jpa;
    private final ProductFormatJpaRepository formats;
    private final ProductEntityMapper mapper;

    @Override
    public PageResult<Product> find(String text, Boolean active, PageQuery page) {
        Specification<ProductEntity> filter = Queries.<ProductEntity>contains(text, "sku", "name", "category")
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "sku")), mapper::toDomain);
    }

    @Override
    public Optional<Product> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySku(Code sku) {
        return jpa.existsBySku(sku.value());
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = product.id() == null ? new ProductEntity() : jpa.findById(product.id()).orElseThrow();
        mapper.copy(product, entity);
        return mapper.toDomain(jpa.saveAndFlush(entity));
    }

    @Override
    public List<Product> findBySkus(Collection<Code> skus) {
        return jpa.findBySkuIn(skus.stream().map(Code::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void saveAll(List<Product> products) {
        Map<Long, ProductEntity> stored = jpa
                .findAllById(products.stream().map(Product::id).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(ProductEntity::getId, Function.identity()));
        jpa.saveAllAndFlush(products.stream()
                .map(product -> {
                    ProductEntity entity = product.id() == null ? new ProductEntity() : stored.get(product.id());
                    mapper.copy(product, entity);
                    return entity;
                })
                .toList());
    }

    @Override
    public void delete(long id) {
        formats.deleteAll(formats.findByProductIdIn(List.of(id)));
        jpa.deleteById(id);
    }
}
