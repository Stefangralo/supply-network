package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.model.ProductInputDto;
import com.supplynet.product.application.port.driving.ProductCommand;
import com.supplynet.shared.adapter.driving.web.csv.CsvReader;
import com.supplynet.shared.adapter.driving.web.csv.CsvRow;
import com.supplynet.shared.application.imports.ImportRow;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ProductCsvReader {

    private static final List<String> COLUMNS = List.of(
            "sku", "name", "category", "active");

    private final CsvReader csv;
    private final ProductWebMapper mapper;

    List<ImportRow<ProductCommand>> read(Resource file) {
        return csv.read(file, COLUMNS, ProductCsvReader::toInput, (row, input) -> mapper.toCommand(input));
    }

    private static ProductInputDto toInput(CsvRow row) {
        return new ProductInputDto()
                .sku(row.text("sku"))
                .name(row.text("name"))
                .category(row.text("category"))
                .active(row.bool("active"));
    }
}
