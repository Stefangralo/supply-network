package com.supplynet.product.application;

import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.application.port.driving.ImportProductsUseCase;
import com.supplynet.product.application.port.driving.ProductCommand;
import com.supplynet.product.domain.Product;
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
class ProductImportService implements ImportProductsUseCase {

    private final ProductRepository products;

    @Override
    public ImportReport importAll(List<ImportRow<ProductCommand>> rows, boolean dryRun) {
        List<Code> skus = rows.stream().filter(ImportRow::valid).map(row -> row.value().sku()).distinct().toList();
        Map<Code, Product> stored = products.findBySkus(skus).stream()
                .collect(Collectors.toMap(Product::sku, Function.identity()));
        return ImportPlan.of(rows, ProductCommand::sku, stored, ProductImportService::build)
                .run(dryRun, products::saveAll);
    }

    private static Product build(ProductCommand command, Product stored) {
        return stored == null
                ? command.toProduct(null, null)
                : command.toProduct(stored.id(), stored.version());
    }
}
