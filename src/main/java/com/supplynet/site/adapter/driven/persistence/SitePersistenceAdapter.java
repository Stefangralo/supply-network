package com.supplynet.site.adapter.driven.persistence;

import com.supplynet.shared.adapter.driven.persistence.Queries;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.site.application.port.driven.SiteRepository;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class SitePersistenceAdapter implements SiteRepository {

    private final SiteJpaRepository jpa;
    private final SiteEntityMapper mapper;

    @Override
    public PageResult<Site> find(String text, SiteType type, Boolean active, PageQuery page) {
        Specification<SiteEntity> filter = Queries.<SiteEntity>contains(text, "code", "name", "city")
                .and(Queries.equal("type", type))
                .and(Queries.equal("active", active));
        return Queries.result(jpa.findAll(filter, Queries.pageable(page, "code")), mapper::toDomain);
    }

    @Override
    public Optional<Site> findById(long id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(Code code) {
        return jpa.existsByCode(code.value());
    }

    @Override
    public Site save(Site site) {
        SiteEntity entity = site.id() == null ? new SiteEntity() : jpa.findById(site.id()).orElseThrow();
        mapper.copy(site, entity);
        return mapper.toDomain(jpa.saveAndFlush(entity));
    }

    @Override
    public List<Site> findByCodes(Collection<Code> codes) {
        return jpa.findByCodeIn(codes.stream().map(Code::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void saveAll(List<Site> sites) {
        Map<Long, SiteEntity> stored = jpa
                .findAllById(sites.stream().map(Site::id).filter(Objects::nonNull).toList()).stream()
                .collect(Collectors.toMap(SiteEntity::getId, Function.identity()));
        jpa.saveAllAndFlush(sites.stream()
                .map(site -> {
                    SiteEntity entity = site.id() == null ? new SiteEntity() : stored.get(site.id());
                    mapper.copy(site, entity);
                    return entity;
                })
                .toList());
    }

    @Override
    public void delete(long id) {
        jpa.deleteById(id);
    }
}
