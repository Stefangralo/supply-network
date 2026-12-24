package com.supplynet.site.application;

import com.supplynet.site.application.port.driven.SiteRepository;
import com.supplynet.site.application.port.driving.ImportSitesUseCase;
import com.supplynet.site.application.port.driving.SiteCommand;
import com.supplynet.site.domain.Site;
import com.supplynet.shared.application.imports.ImportPlan;
import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.shared.domain.Code;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class SiteImportService implements ImportSitesUseCase {

    private final SiteRepository sites;

    @Override
    public ImportReport importAll(List<ImportRow<SiteCommand>> rows, boolean dryRun) {
        List<Code> codes = rows.stream().filter(ImportRow::valid).map(row -> row.value().code()).distinct().toList();
        Map<Code, Site> stored = sites.findByCodes(codes).stream()
                .collect(Collectors.toMap(Site::code, Function.identity()));
        return ImportPlan.of(rows, SiteCommand::code, stored, SiteImportService::build)
                .run(dryRun, sites::saveAll);
    }

    private static Site build(SiteCommand command, Site stored) {
        return stored == null
                ? command.toSite(null, null)
                : command.toSite(stored.id(), stored.version());
    }
}
