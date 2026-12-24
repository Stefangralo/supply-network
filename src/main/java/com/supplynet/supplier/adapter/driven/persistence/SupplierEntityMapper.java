package com.supplynet.supplier.adapter.driven.persistence;

import com.supplynet.shared.mapping.MappingConfig;
import com.supplynet.supplier.domain.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class)
interface SupplierEntityMapper {

    Supplier toDomain(SupplierEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(Supplier supplier, @MappingTarget SupplierEntity entity);
}
