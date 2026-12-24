package com.supplynet.product.domain;

import com.supplynet.shared.domain.InvalidDataException;
import java.util.regex.Pattern;

/**
 * GS1 barcode number. Accepts GTIN-8, 12, 13 and 14, and keeps all of them with 14 digits,
 * so the same item written with and without leading zeros is recognised as one.
 */
public record Gtin(String value) {

    private static final Pattern VALID = Pattern.compile("[0-9]{8}|[0-9]{12,14}");

    public Gtin {
        value = value.trim();
        if (!VALID.matcher(value).matches()) {
            throw new InvalidDataException("INVALID_GTIN", "A GTIN has 8, 12, 13 or 14 digits");
        }
        value = "0".repeat(14 - value.length()) + value;
        if (checkDigit(value) != value.charAt(13) - '0') {
            throw new InvalidDataException("INVALID_GTIN", "The check digit of GTIN " + value + " is wrong");
        }
    }

    private static int checkDigit(String digits) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            sum += (digits.charAt(i) - '0') * (i % 2 == 0 ? 3 : 1);
        }
        return (10 - sum % 10) % 10;
    }

    @Override
    public String toString() {
        return value;
    }
}
