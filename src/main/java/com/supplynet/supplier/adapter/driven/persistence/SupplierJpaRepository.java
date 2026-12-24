package com.supplynet.supplier.adapter.driven.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface SupplierJpaRepository extends JpaRepository<SupplierEntity, Long>, JpaSpecificationExecutor<SupplierEntity> {

    boolean existsByCode(String code);

    List<SupplierEntity> findByCodeIn(Collection<String> codes);
}
