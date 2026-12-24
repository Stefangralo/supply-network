package com.supplynet.site.adapter.driving.web;

import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;

record SiteResponse(
        Long id,
        String code,
        String name,
        SiteType type,
        String city,
        String country,
        String timezone,
        boolean active) {

    static SiteResponse of(Site site) {
        return new SiteResponse(
                site.id(),
                site.code().value(),
                site.name(),
                site.type(),
                site.city(),
                site.country().code(),
                site.timezone().value(),
                site.active());
    }
}
