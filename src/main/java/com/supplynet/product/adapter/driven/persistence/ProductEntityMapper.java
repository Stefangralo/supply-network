package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class)
interface ProductEntityMapper {

    Product toDomain(ProductEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(Product product, @MappingTarget ProductEntity entity);
}
