package com.supplynet.site.adapter.driven.persistence;

import com.supplynet.shared.mapping.MappingConfig;
import com.supplynet.site.domain.Site;
import com.supplynet.site.mapping.TimeZoneIdMapper;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = MappingConfig.class, uses = TimeZoneIdMapper.class)
interface SiteEntityMapper {

    Site toDomain(SiteEntity entity);

    /** The id and the timestamps belong to the entity. */
    void copy(Site site, @MappingTarget SiteEntity entity);
}
