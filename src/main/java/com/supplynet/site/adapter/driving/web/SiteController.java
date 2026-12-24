package com.supplynet.site.adapter.driving.web;

import com.supplynet.api.SitesApi;
import com.supplynet.api.model.ImportReportDto;
import com.supplynet.api.model.SiteDto;
import com.supplynet.api.model.SiteInputDto;
import com.supplynet.api.model.SitePageDto;
import com.supplynet.api.model.SiteTypeDto;
import com.supplynet.shared.adapter.driving.web.csv.ImportReportMapper;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.site.application.port.driving.ImportSitesUseCase;
import com.supplynet.site.application.port.driving.ManageSitesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class SiteController implements SitesApi {

    private final ManageSitesUseCase sites;
    private final ImportSitesUseCase imports;
    private final SiteWebMapper mapper;
    private final SiteCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<SitePageDto> listSites(
            String q, SiteTypeDto type, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toDto(sites.list(q, mapper.toDomain(type), active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<SiteDto> getSite(Long id) {
        return ResponseEntity.ok(mapper.toDto(sites.get(id)));
    }

    @Override
    public ResponseEntity<SiteDto> createSite(SiteInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(sites.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<SiteDto> updateSite(Long id, SiteInputDto input) {
        return ResponseEntity.ok(mapper.toDto(sites.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteSite(Long id) {
        sites.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importSites(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
