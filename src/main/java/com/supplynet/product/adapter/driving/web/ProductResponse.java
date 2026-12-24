package com.supplynet.product.adapter.driving.web;

import com.supplynet.product.domain.Product;

record ProductResponse(
        Long id,
        String sku,
        String name,
        String category,
        boolean active) {

    static ProductResponse of(Product product) {
        return new ProductResponse(
                product.id(),
                product.sku().value(),
                product.name(),
                product.category(),
                product.active());
    }
}
