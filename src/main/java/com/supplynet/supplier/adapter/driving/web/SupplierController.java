package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.supplier.application.port.driving.ManageSuppliersUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
class SupplierController {

    private final ManageSuppliersUseCase suppliers;

    @GetMapping
    PageResult<SupplierResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return suppliers.list(q, active, new PageQuery(page, size)).map(SupplierResponse::of);
    }

    @GetMapping("/{id}")
    SupplierResponse get(@PathVariable long id) {
        return SupplierResponse.of(suppliers.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SupplierResponse create(@Valid @RequestBody SupplierRequest request) {
        return SupplierResponse.of(suppliers.create(request.toCommand()));
    }

    @PutMapping("/{id}")
    SupplierResponse update(@PathVariable long id, @Valid @RequestBody SupplierRequest request) {
        return SupplierResponse.of(suppliers.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        suppliers.delete(id);
    }
}
