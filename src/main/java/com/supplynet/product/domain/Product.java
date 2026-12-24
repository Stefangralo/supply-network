package com.supplynet.product.domain;

import com.supplynet.shared.domain.Code;

public record Product(
        Long id,
        Long version,
        Code sku,
        String name,
        String category,
        boolean active) {
}
