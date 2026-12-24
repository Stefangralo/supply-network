package com.supplynet.site.application.port.driving;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;

public interface ManageSitesUseCase {

    PageResult<Site> list(String text, SiteType type, Boolean active, PageQuery page);

    Site get(long id);

    Site create(SiteCommand command);

    Site update(long id, SiteCommand command);

    void delete(long id);
}
