package com.supplynet.supplier.application.port.driving;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.supplier.domain.Supplier;

/** @param version the one that was read; only updates need it */
public record SupplierCommand(
        Code code,
        String name,
        Country country,
        String email,
        boolean active,
        Long version) {

    public Supplier toSupplier(Long id, Long version) {
        return new Supplier(id, version, code, name, country, email, active);
    }
}
