package com.supplynet.site.application.port.driving;

import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportSitesUseCase {

    /** Creates or updates by code. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<SiteCommand>> rows, boolean dryRun);
}
