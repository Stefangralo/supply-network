package com.supplynet.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.supplynet.shared.domain.InvalidDataException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GtinTest {

    @ParameterizedTest
    @CsvSource({
            "96385074, 00000096385074",
            "036000291452, 00036000291452",
            "4006381333931, 04006381333931",
            "10012345678902, 10012345678902"})
    void keepsEveryLengthAs14Digits(String written, String stored) {
        assertThat(new Gtin(written).value()).isEqualTo(stored);
    }

    @ParameterizedTest
    @ValueSource(strings = {"4006381333932", "123", "123456789", "40063813339AB", ""})
    void rejectsWrongNumbers(String written) {
        assertThatThrownBy(() -> new Gtin(written)).isInstanceOf(InvalidDataException.class);
    }
}
