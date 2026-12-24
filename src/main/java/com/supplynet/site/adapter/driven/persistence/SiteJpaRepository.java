package com.supplynet.site.adapter.driven.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface SiteJpaRepository extends JpaRepository<SiteEntity, Long>, JpaSpecificationExecutor<SiteEntity> {

    boolean existsByCode(String code);
}
