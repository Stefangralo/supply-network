package com.supplynet.site.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.Country;
import com.supplynet.site.application.port.driven.SiteRepository;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import com.supplynet.site.domain.TimeZoneId;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class SitePersistenceAdapter implements SiteRepository {

    private final SiteJpaRepository jpa;

    @Override
    public PageResult<Site> find(String text, SiteType type, Boolean active, PageQuery page) {
        Specification<SiteEntity> filter = Queries.<SiteEntity>contains(text, "code", "name", "city")
                .and(Queries.equal("type", type))
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "code")), SitePersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Site> findById(long id) {
        return jpa.findById(id).map(SitePersistenceAdapter::toDomain);
    }

    @Override
    public boolean existsByCode(Code code) {
        return jpa.existsByCode(code.value());
    }

    @Override
    public Site save(Site site) {
        SiteEntity entity = site.id() == null ? new SiteEntity() : jpa.findById(site.id()).orElseThrow();
        entity.setCode(site.code().value());
        entity.setName(site.name());
        entity.setType(site.type());
        entity.setCity(site.city());
        entity.setCountry(site.country().code());
        entity.setTimezone(site.timezone().value());
        entity.setActive(site.active());
        return toDomain(jpa.save(entity));
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }

    private static Site toDomain(SiteEntity entity) {
        return new Site(
                entity.getId(),
                new Code(entity.getCode()),
                entity.getName(),
                entity.getType(),
                entity.getCity(),
                new Country(entity.getCountry()),
                new TimeZoneId(entity.getTimezone()),
                entity.isActive());
    }
}
