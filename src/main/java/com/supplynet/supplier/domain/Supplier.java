package com.supplynet.supplier.domain;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;

public record Supplier(
        Long id,
        Long version,
        Code code,
        String name,
        Country country,
        String email,
        boolean active) {
}
