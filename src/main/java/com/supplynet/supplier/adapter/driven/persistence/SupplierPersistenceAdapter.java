package com.supplynet.supplier.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.supplier.application.port.driven.SupplierRepository;
import com.supplynet.supplier.domain.Supplier;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class SupplierPersistenceAdapter implements SupplierRepository {

    private final SupplierJpaRepository jpa;
    private final SupplierEntityMapper mapper;

    @Override
    public PageResult<Supplier> find(String text, Boolean active, PageQuery page) {
        Specification<SupplierEntity> filter = Queries.<SupplierEntity>contains(text, "code", "name")
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "code")), mapper::toDomain);
    }

    @Override
    public Optional<Supplier> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(Code code) {
        return jpa.existsByCode(code.value());
    }

    @Override
    public Supplier save(Supplier supplier) {
        SupplierEntity entity = supplier.id() == null
                ? new SupplierEntity()
                : jpa.findById(supplier.id()).orElseThrow();
        mapper.copy(supplier, entity);
        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
