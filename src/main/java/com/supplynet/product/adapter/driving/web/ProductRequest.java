package com.supplynet.product.adapter.driving.web;

import com.supplynet.product.application.port.driving.ProductCommand;
import com.supplynet.shared.domain.Code;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record ProductRequest(
        @NotBlank String sku,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 80) String category,
        @NotNull Boolean active) {

    ProductCommand toCommand() {
        return new ProductCommand(new Code(sku), name, category, active);
    }
}
