package com.supplynet.site.application;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.ConflictException;
import com.supplynet.shared.domain.NotFoundException;
import com.supplynet.shared.domain.Versions;
import com.supplynet.site.application.port.driven.SiteRepository;
import com.supplynet.site.application.port.driving.ManageSitesUseCase;
import com.supplynet.site.application.port.driving.SiteCommand;
import com.supplynet.site.domain.Site;
import com.supplynet.site.domain.SiteType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class SiteService implements ManageSitesUseCase {

    private final SiteRepository sites;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Site> list(String text, SiteType type, Boolean active, PageQuery page) {
        return sites.find(text, type, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public Site get(long id) {
        return sites.findById(id).orElseThrow(() -> new NotFoundException("Site", id));
    }

    @Override
    public Site create(SiteCommand command) {
        requireFreeCode(command);
        return sites.save(command.toSite(null, null));
    }

    @Override
    public Site update(long id, SiteCommand command) {
        Site current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        if (!current.code().equals(command.code())) {
            requireFreeCode(command);
        }
        return sites.save(command.toSite(id, current.version()));
    }

    @Override
    public void delete(long id) {
        get(id);
        sites.delete(id);
    }

    private void requireFreeCode(SiteCommand command) {
        if (sites.existsByCode(command.code())) {
            throw new ConflictException("DUPLICATE_CODE",
                    "There is already a site with code " + command.code());
        }
    }
}
