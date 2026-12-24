package com.supplynet.site.adapter.driving.web;

import com.supplynet.api.model.SiteDto;
import com.supplynet.api.model.SiteInputDto;
import com.supplynet.api.model.SitePageDto;
import com.supplynet.api.model.SiteTypeDto;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.mapping.MappingConfig;
import com.supplynet.site.application.port.driving.SiteCommand;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import com.supplynet.site.mapping.TimeZoneIdMapper;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class, uses = TimeZoneIdMapper.class)
interface SiteWebMapper {

    SiteDto toDto(Site site);

    SitePageDto toDto(PageResult<Site> page);

    SiteType toDomain(SiteTypeDto type);

    SiteCommand toCommand(SiteInputDto input);
}
