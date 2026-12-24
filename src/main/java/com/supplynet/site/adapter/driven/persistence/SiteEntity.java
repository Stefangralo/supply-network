package com.supplynet.site.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.BaseEntity;
import com.supplynet.site.domain.SiteType;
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
@Table(name = "site")
class SiteEntity extends BaseEntity {

    private String code;
    private String name;
    @Enumerated(EnumType.STRING)
    private SiteType type;
    private String city;
    private String country;
    private String timezone;
    private boolean active;
}
