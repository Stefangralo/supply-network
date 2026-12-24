package com.supplynet.product.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Table(name = "product")
class ProductEntity extends BaseEntity {

    private String sku;
    private String name;
    private String category;
    private boolean active;
}
