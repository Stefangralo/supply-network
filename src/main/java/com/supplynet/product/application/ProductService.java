package com.supplynet.product.application;

import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.application.port.driving.ManageProductsUseCase;
import com.supplynet.product.application.port.driving.ProductCommand;
import com.supplynet.product.domain.Product;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.ConflictException;
import com.supplynet.shared.domain.NotFoundException;
import com.supplynet.shared.domain.Versions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class ProductService implements ManageProductsUseCase {

    private final ProductRepository products;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Product> list(String text, Boolean active, PageQuery page) {
        return products.find(text, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public Product get(long id) {
        return products.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }

    @Override
    public Product create(ProductCommand command) {
        requireFreeSku(command);
        return products.save(command.toProduct(null, null));
    }

    @Override
    public Product update(long id, ProductCommand command) {
        Product current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        if (!current.sku().equals(command.sku())) {
            requireFreeSku(command);
        }
        return products.save(command.toProduct(id, current.version()));
    }

    @Override
    public void delete(long id) {
        get(id);
        products.delete(id);
    }

    private void requireFreeSku(ProductCommand command) {
        if (products.existsBySku(command.sku())) {
            throw new ConflictException("DUPLICATE_CODE",
                    "There is already a product with SKU " + command.sku());
        }
    }
}
