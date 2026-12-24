package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.api.SuppliersApi;
import com.supplynet.api.model.ImportReportDto;
import com.supplynet.api.model.SupplierDto;
import com.supplynet.api.model.SupplierInputDto;
import com.supplynet.api.model.SupplierPageDto;
import com.supplynet.shared.adapter.driving.web.csv.ImportReportMapper;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.supplier.application.port.driving.ImportSuppliersUseCase;
import com.supplynet.supplier.application.port.driving.ManageSuppliersUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class SupplierController implements SuppliersApi {

    private final ManageSuppliersUseCase suppliers;
    private final ImportSuppliersUseCase imports;
    private final SupplierWebMapper mapper;
    private final SupplierCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<SupplierPageDto> listSuppliers(
            String q, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toDto(suppliers.list(q, active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<SupplierDto> getSupplier(Long id) {
        return ResponseEntity.ok(mapper.toDto(suppliers.get(id)));
    }

    @Override
    public ResponseEntity<SupplierDto> createSupplier(SupplierInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(suppliers.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<SupplierDto> updateSupplier(Long id, SupplierInputDto input) {
        return ResponseEntity.ok(mapper.toDto(suppliers.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteSupplier(Long id) {
        suppliers.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importSuppliers(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
