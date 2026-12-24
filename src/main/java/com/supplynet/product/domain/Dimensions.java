package com.supplynet.product.domain;

import com.supplynet.shared.domain.InvalidDataException;

/** Outer measurements of one packed format, in millimetres. */
public record Dimensions(int lengthMm, int widthMm, int heightMm) {

    public Dimensions {
        if (lengthMm < 1 || widthMm < 1 || heightMm < 1) {
            throw new InvalidDataException("INVALID_DIMENSIONS", "Every measurement must be positive");
        }
    }
}
