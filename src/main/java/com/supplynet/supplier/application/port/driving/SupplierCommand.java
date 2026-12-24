package com.supplynet.supplier.application.port.driving;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.supplier.domain.Supplier;

public record SupplierCommand(
        Code code,
        String name,
        Country country,
        String email,
        boolean active) {

    public Supplier toSupplier(Long id) {
        return new Supplier(id, code, name, country, email, active);
    }
}
