package com.supplynet.supplier.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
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

    @Override
    public PageResult<Supplier> find(String text, Boolean active, PageQuery page) {
        Specification<SupplierEntity> filter = Queries.<SupplierEntity>contains(text, "code", "name")
                .and(Queries.equal("active", active));
        return Queries.result(
                jpa.findAll(filter, Queries.pageable(page, "code")), SupplierPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Supplier> findById(long id) {
        return jpa.findById(id).map(SupplierPersistenceAdapter::toDomain);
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
        entity.setCode(supplier.code().value());
        entity.setName(supplier.name());
        entity.setCountry(supplier.country().code());
        entity.setEmail(supplier.email());
        entity.setActive(supplier.active());
        return toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    private static Supplier toDomain(SupplierEntity entity) {
        return new Supplier(
                entity.getId(),
                new Code(entity.getCode()),
                entity.getName(),
                new Country(entity.getCountry()),
                entity.getEmail(),
                entity.isActive());
    }
}
