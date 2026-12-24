package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.api.model.SupplierInputDto;
import com.supplynet.shared.adapter.driving.web.csv.CsvReader;
import com.supplynet.shared.adapter.driving.web.csv.CsvRow;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.supplier.application.port.driving.SupplierCommand;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SupplierCsvReader {

    private static final List<String> COLUMNS = List.of(
            "code", "name", "country", "email", "active");

    private final CsvReader csv;
    private final SupplierWebMapper mapper;

    List<ImportRow<SupplierCommand>> read(Resource file) {
        return csv.read(file, COLUMNS, SupplierCsvReader::toInput, (row, input) -> mapper.toCommand(input));
    }

    private static SupplierInputDto toInput(CsvRow row) {
        return new SupplierInputDto()
                .code(row.text("code"))
                .name(row.text("name"))
                .country(row.text("country"))
                .email(row.text("email"))
                .active(row.bool("active"));
    }
}
