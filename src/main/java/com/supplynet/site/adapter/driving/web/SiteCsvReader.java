package com.supplynet.site.adapter.driving.web;

import com.supplynet.api.model.SiteInputDto;
import com.supplynet.api.model.SiteTypeDto;
import com.supplynet.shared.adapter.driving.web.csv.CsvReader;
import com.supplynet.shared.adapter.driving.web.csv.CsvRow;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.site.application.port.driving.SiteCommand;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SiteCsvReader {

    private static final List<String> COLUMNS = List.of(
            "code", "name", "type", "city", "country", "timezone", "active");

    private final CsvReader csv;
    private final SiteWebMapper mapper;

    List<ImportRow<SiteCommand>> read(Resource file) {
        return csv.read(file, COLUMNS, SiteCsvReader::toInput, (row, input) -> mapper.toCommand(input));
    }

    private static SiteInputDto toInput(CsvRow row) {
        return new SiteInputDto()
                .code(row.text("code"))
                .name(row.text("name"))
                .type(row.parse("type", SiteTypeDto::fromValue, "is not a site type"))
                .city(row.text("city"))
                .country(row.text("country"))
                .timezone(row.text("timezone"))
                .active(row.bool("active"));
    }
}
