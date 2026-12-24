package com.supplynet.product.domain;

import com.supplynet.shared.domain.Code;

public record Product(
        Long id,
        Code sku,
        String name,
        String category,
        boolean active) {
}
