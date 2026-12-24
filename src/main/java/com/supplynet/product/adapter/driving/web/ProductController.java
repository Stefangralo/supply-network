package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.ProductsApi;
import com.supplynet.api.model.ImportReportDto;
import com.supplynet.api.model.ProductDto;
import com.supplynet.api.model.ProductInputDto;
import com.supplynet.api.model.ProductPageDto;
import com.supplynet.product.application.port.driving.ImportProductsUseCase;
import com.supplynet.product.application.port.driving.ManageProductsUseCase;
import com.supplynet.shared.adapter.driving.web.csv.ImportReportMapper;
import com.supplynet.shared.application.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class ProductController implements ProductsApi {

    private final ManageProductsUseCase products;
    private final ImportProductsUseCase imports;
    private final ProductWebMapper mapper;
    private final ProductCsvReader csv;
    private final ImportReportMapper reports;

    @Override
    public ResponseEntity<ProductPageDto> listProducts(
            String q, Boolean active, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toDto(products.list(q, active, new PageQuery(page, size))));
    }

    @Override
    public ResponseEntity<ProductDto> getProduct(Long id) {
        return ResponseEntity.ok(mapper.toDto(products.get(id)));
    }

    @Override
    public ResponseEntity<ProductDto> createProduct(ProductInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(products.create(mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<ProductDto> updateProduct(Long id, ProductInputDto input) {
        return ResponseEntity.ok(mapper.toDto(products.update(id, mapper.toCommand(input))));
    }

    @Override
    public ResponseEntity<Void> deleteProduct(Long id) {
        products.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<ImportReportDto> importProducts(Resource body, Boolean dryRun) {
        return ResponseEntity.ok(reports.toDto(imports.importAll(csv.read(body), dryRun)));
    }
}
