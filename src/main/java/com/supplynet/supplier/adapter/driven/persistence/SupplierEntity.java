package com.supplynet.supplier.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "supplier")
class SupplierEntity extends BaseEntity {

    private String code;
    private String name;
    private String country;
    private String email;
    private boolean active;
}
