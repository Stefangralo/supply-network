package com.supplynet.site.application.port.driven;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SiteRepository {

    /** Sorted by code. Null filters match everything. */
    PageResult<Site> find(String text, SiteType type, Boolean active, PageQuery page);

    Optional<Site> findById(long id);

    boolean existsByCode(Code code);

    /** Inserts when the id is null; otherwise updates. */
    Site save(Site site);

    /** Same as save, for many at once. */
    void saveAll(List<Site> sites);

    List<Site> findByCodes(Collection<Code> codes);

    void delete(long id);
}
