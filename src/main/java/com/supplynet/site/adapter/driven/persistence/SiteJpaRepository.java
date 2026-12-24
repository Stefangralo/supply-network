package com.supplynet.site.adapter.driven.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface SiteJpaRepository extends JpaRepository<SiteEntity, Long>, JpaSpecificationExecutor<SiteEntity> {

    boolean existsByCode(String code);

    List<SiteEntity> findByCodeIn(Collection<String> codes);
}
