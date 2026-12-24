package com.supplynet.product.domain;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.InvalidDataException;

/**
 * One way a product is packed, such as a box of 6.
 *
 * @param baseUnits   single units inside one of these: 1 for a bottle, 6 for a box of 6
 * @param gtin        optional; each format of a product has its own
 * @param weightGrams gross weight, packaging included; optional
 * @param dimensions  optional
 */
public record ProductFormat(
        Long id,
        Long version,
        long productId,
        Code code,
        Packaging packaging,
        int baseUnits,
        Gtin gtin,
        Integer weightGrams,
        Dimensions dimensions,
        boolean active) {

    public ProductFormat {
        if (baseUnits < 1 || (packaging == Packaging.UNIT && baseUnits != 1)) {
            throw new InvalidDataException("INVALID_BASE_UNITS",
                    "A format holds at least one unit, and a UNIT holds exactly one");
        }
        if (weightGrams != null && weightGrams < 1) {
            throw new InvalidDataException("INVALID_WEIGHT", "The weight must be positive");
        }
    }
}
