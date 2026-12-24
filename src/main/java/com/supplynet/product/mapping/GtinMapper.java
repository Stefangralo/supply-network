package com.supplynet.product.mapping;

import com.supplynet.product.domain.Gtin;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GtinMapper {

    default Gtin toGtin(String value) {
        return value == null ? null : new Gtin(value);
    }

    default String fromValue(Gtin gtin) {
        return gtin == null ? null : gtin.value();
    }
}
