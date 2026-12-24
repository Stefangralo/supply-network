package com.supplynet.product.application.port.driving;

import com.supplynet.shared.domain.Code;

/** @param sku the product the format belongs to */
public record ProductFormatImport(Code sku, ProductFormatCommand format) {
}
