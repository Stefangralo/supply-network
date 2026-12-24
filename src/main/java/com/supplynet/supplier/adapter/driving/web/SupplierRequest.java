package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.supplier.application.port.driving.SupplierCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record SupplierRequest(
        @NotBlank String code,
        @NotBlank @Size(max = 200) String name,
        @NotBlank String country,
        @Email @Size(max = 200) String email,
        @NotNull Boolean active) {

    SupplierCommand toCommand() {
        return new SupplierCommand(new Code(code), name, new Country(country), email, active);
    }
}
