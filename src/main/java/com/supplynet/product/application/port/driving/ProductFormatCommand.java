package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.Packaging;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;

public record ProductFormatCommand(Code code, Packaging packaging, int baseUnits, Gtin gtin, boolean active) {

    public ProductFormat toProductFormat(Long id, long productId) {
        return new ProductFormat(id, productId, code, packaging, baseUnits, gtin, active);
    }
}
