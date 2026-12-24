package com.supplynet.product.application.port.driving;

import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import java.util.List;

public interface ImportProductsUseCase {

    /** Creates or updates by sku. All the rows are saved, or none if one of them is wrong. */
    ImportReport importAll(List<ImportRow<ProductCommand>> rows, boolean dryRun);
}
