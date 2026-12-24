package com.supplynet.site.application.port.driving;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import com.supplynet.site.domain.TimeZoneId;

public record SiteCommand(
        Code code,
        String name,
        SiteType type,
        String city,
        Country country,
        TimeZoneId timezone,
        boolean active) {

    public Site toSite(Long id) {
        return new Site(id, code, name, type, city, country, timezone, active);
    }
}
