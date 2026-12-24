package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.domain.Product;
import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class ProductPersistenceAdapter implements ProductRepository {

    private final ProductJpaRepository jpa;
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
        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
