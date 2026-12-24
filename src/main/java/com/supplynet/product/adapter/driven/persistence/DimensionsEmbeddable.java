package com.supplynet.product.adapter.driven.persistence;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
class DimensionsEmbeddable {

    private Integer lengthMm;
    private Integer widthMm;
    private Integer heightMm;
}
