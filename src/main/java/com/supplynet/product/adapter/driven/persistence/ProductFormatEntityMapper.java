package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.domain.ProductFormat;
import com.supplynet.product.mapping.GtinMapper;
import com.supplynet.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, uses = GtinMapper.class)
interface ProductFormatEntityMapper {

    ProductFormat toDomain(ProductFormatEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(ProductFormat productFormat, @MappingTarget ProductFormatEntity entity);
}
