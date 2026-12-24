package com.supplynet.product.application.port.driving;

import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportProductFormatsUseCase {

    /** Creates or updates by SKU and code. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<ProductFormatImport>> rows, boolean dryRun);
}
