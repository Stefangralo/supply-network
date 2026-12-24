package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.domain.Code;

/** @param version the one that was read; only updates need it */
public record ProductCommand(
        Code sku,
        String name,
        String category,
        boolean active,
        Long version) {

    public Product toProduct(Long id, Long version) {
        return new Product(id, version, sku, name, category, active);
    }
}
