package com.supplynet.product.adapter.driving.web;

import com.supplynet.product.application.port.driving.ManageProductFormatsUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/{productId}/formats")
@RequiredArgsConstructor
class ProductFormatController {

    private final ManageProductFormatsUseCase formats;

    @GetMapping
    List<ProductFormatResponse> list(@PathVariable long productId) {
        return formats.list(productId).stream().map(ProductFormatResponse::of).toList();
    }

    @GetMapping("/{id}")
    ProductFormatResponse get(@PathVariable long productId, @PathVariable long id) {
        return ProductFormatResponse.of(formats.get(productId, id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductFormatResponse create(@PathVariable long productId, @Valid @RequestBody ProductFormatRequest request) {
        return ProductFormatResponse.of(formats.create(productId, request.toCommand()));
    }

    @PutMapping("/{id}")
    ProductFormatResponse update(
            @PathVariable long productId, @PathVariable long id, @Valid @RequestBody ProductFormatRequest request) {
        return ProductFormatResponse.of(formats.update(productId, id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long productId, @PathVariable long id) {
        formats.delete(productId, id);
    }
}
