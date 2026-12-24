package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.supplier.domain.Supplier;

record SupplierResponse(
        Long id,
        String code,
        String name,
        String country,
        String email,
        boolean active) {

    static SupplierResponse of(Supplier supplier) {
        return new SupplierResponse(
                supplier.id(),
                supplier.code().value(),
                supplier.name(),
                supplier.country().code(),
                supplier.email(),
                supplier.active());
    }
}
