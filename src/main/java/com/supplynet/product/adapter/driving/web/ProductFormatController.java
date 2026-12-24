package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.ProductFormatsApi;
import com.supplynet.api.model.ImportReportDto;
import com.supplynet.api.model.ProductFormatDto;
import com.supplynet.api.model.ProductFormatInputDto;
import com.supplynet.product.application.port.driving.ImportProductFormatsUseCase;
import com.supplynet.product.application.port.driving.ManageProductFormatsUseCase;
import com.supplynet.shared.adapter.driving.web.csv.ImportReportMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class ProductFormatController implements ProductFormatsApi {

    private final ManageProductFormatsUseCase formats;
    private final ImportProductFormatsUseCase imports;
    private final ProductFormatWebMapper mapper;
    private final ProductFormatCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<List<ProductFormatDto>> listProductFormats(Long productId) {
        return ResponseEntity.ok(mapper.toDtos(formats.list(productId)));
    }

    @Override
    public ResponseEntity<ProductFormatDto> getProductFormat(Long productId, Long id) {
        return ResponseEntity.ok(mapper.toDto(formats.get(productId, id)));
    }

    @Override
    public ResponseEntity<ProductFormatDto> createProductFormat(Long productId, ProductFormatInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(formats.create(productId, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<ProductFormatDto> updateProductFormat(Long productId, Long id, ProductFormatInputDto input) {
        return ResponseEntity.ok(mapper.toDto(formats.update(productId, id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteProductFormat(Long productId, Long id) {
        formats.delete(productId, id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importProductFormats(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
