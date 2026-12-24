package com.supplynet.shared.adapter.driving.web.csv;

import com.supplynet.api.model.ImportReportDto;
import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class)
public interface ImportReportMapper {

    ImportReportDto toDto(ImportReport report);
}
