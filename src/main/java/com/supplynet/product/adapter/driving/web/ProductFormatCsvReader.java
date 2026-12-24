package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.model.DimensionsDto;
import com.supplynet.api.model.PackagingDto;
import com.supplynet.api.model.ProductFormatInputDto;
import com.supplynet.product.application.port.driving.ProductFormatImport;
import com.supplynet.shared.adapter.driving.web.csv.CsvReader;
import com.supplynet.shared.adapter.driving.web.csv.CsvRow;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.shared.domain.Code;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ProductFormatCsvReader {

    private static final List<String> COLUMNS = List.of(
            "sku", "code", "packaging", "baseUnits", "gtin",
            "weightGrams", "lengthMm", "widthMm", "heightMm", "active");

    private final CsvReader csv;
    private final ProductFormatWebMapper mapper;

    List<ImportRow<ProductFormatImport>> read(Resource file) {
        return csv.read(file, COLUMNS, ProductFormatCsvReader::toInput, (row, input) ->
                new ProductFormatImport(new Code(row.text("sku")), mapper.toCommand(input)));
    }

    private static ProductFormatInputDto toInput(CsvRow row) {
        row.requiredText("sku");
        return new ProductFormatInputDto()
                .code(row.text("code"))
                .packaging(row.parse("packaging", PackagingDto::fromValue, "is not a packaging"))
                .baseUnits(row.integer("baseUnits"))
                .gtin(row.text("gtin"))
                .weightGrams(row.integer("weightGrams"))
                .dimensions(dimensions(row))
                .active(row.bool("active"));
    }

    /** Either the three measurements or none. */
    private static DimensionsDto dimensions(CsvRow row) {
        if (row.text("lengthMm") == null && row.text("widthMm") == null && row.text("heightMm") == null) {
            return null;
        }
        return new DimensionsDto()
                .lengthMm(row.integer("lengthMm"))
                .widthMm(row.integer("widthMm"))
                .heightMm(row.integer("heightMm"));
    }
}
