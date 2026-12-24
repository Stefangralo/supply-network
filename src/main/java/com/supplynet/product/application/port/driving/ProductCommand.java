package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.domain.Code;

public record ProductCommand(
        Code sku,
        String name,
        String category,
        boolean active) {

    public Product toProduct(Long id) {
        return new Product(id, sku, name, category, active);
    }
}
