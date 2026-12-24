package com.supplynet.site.adapter.driving.web;

import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.site.application.port.driving.SiteCommand;
import com.supplynet.site.domain.SiteType;
import com.supplynet.site.domain.TimeZoneId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record SiteRequest(
        @NotBlank String code,
        @NotBlank @Size(max = 200) String name,
        @NotNull SiteType type,
        @NotBlank @Size(max = 120) String city,
        @NotBlank String country,
        @NotBlank String timezone,
        @NotNull Boolean active) {

    SiteCommand toCommand() {
        return new SiteCommand(
                new Code(code), name, type, city, new Country(country), new TimeZoneId(timezone), active);
    }
}
