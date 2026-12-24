package com.supplynet.product.adapter.driving.web;

import com.supplynet.product.application.port.driving.ProductFormatCommand;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.Packaging;
import com.supplynet.shared.domain.Code;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record ProductFormatRequest(
        @NotBlank String code,
        @NotNull Packaging packaging,
        @NotNull @Positive Integer baseUnits,
        String gtin,
        @NotNull Boolean active) {

    ProductFormatCommand toCommand() {
        return new ProductFormatCommand(
                new Code(code), packaging, baseUnits, gtin == null ? null : new Gtin(gtin), active);
    }
}
