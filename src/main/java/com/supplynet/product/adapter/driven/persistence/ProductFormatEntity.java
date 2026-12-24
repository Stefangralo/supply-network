package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.product.domain.Packaging;
import com.supplynet.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "product_format")
class ProductFormatEntity extends BaseEntity {

    private Long productId;
    private String code;
    @Enumerated(EnumType.STRING)
    private Packaging packaging;
    private int baseUnits;
    private String gtin;
    private Integer weightGrams;
    @Embedded
    private DimensionsEmbeddable dimensions;
    private boolean active;
}
