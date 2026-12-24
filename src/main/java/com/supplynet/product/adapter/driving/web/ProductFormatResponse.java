package com.supplynet.product.adapter.driving.web;

import com.supplynet.product.domain.Packaging;
import com.supplynet.product.domain.ProductFormat;

record ProductFormatResponse(
        Long id,
        long productId,
        String code,
        Packaging packaging,
        int baseUnits,
        String gtin,
        boolean active) {

    static ProductFormatResponse of(ProductFormat format) {
        return new ProductFormatResponse(
                format.id(),
                format.productId(),
                format.code().value(),
                format.packaging(),
                format.baseUnits(),
                format.gtin() == null ? null : format.gtin().value(),
                format.active());
    }
}
