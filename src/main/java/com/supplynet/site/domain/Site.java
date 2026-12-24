package com.supplynet.site.domain;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;

/** A warehouse or store of the network. */
public record Site(
        Long id,
        Long version,
        Code code,
        String name,
        SiteType type,
        String city,
        Country country,
        TimeZoneId timezone,
        boolean active) {
}
