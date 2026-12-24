package com.supplynet.site.application.port.driving;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import com.supplynet.site.domain.TimeZoneId;

/** @param version the one that was read; only updates need it */
public record SiteCommand(
        Code code,
        String name,
        SiteType type,
        String city,
        Country country,
        TimeZoneId timezone,
        boolean active,
        Long version) {

    public Site toSite(Long id, Long version) {
        return new Site(id, version, code, name, type, city, country, timezone, active);
    }
}
