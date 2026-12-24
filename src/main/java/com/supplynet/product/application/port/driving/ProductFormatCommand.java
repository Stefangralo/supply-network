package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.Dimensions;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.Packaging;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;

/** @param version the one that was read; only updates need it */
public record ProductFormatCommand(
        Code code,
        Packaging packaging,
        int baseUnits,
        Gtin gtin,
        Integer weightGrams,
        Dimensions dimensions,
        boolean active,
        Long version) {

    public ProductFormat toProductFormat(Long id, Long version, long productId) {
        return new ProductFormat(
                id, version, productId, code, packaging, baseUnits, gtin, weightGrams, dimensions, active);
    }
}
