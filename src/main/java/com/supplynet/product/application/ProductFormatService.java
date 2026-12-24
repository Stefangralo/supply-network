package com.supplynet.product.application;

import com.supplynet.product.application.port.driven.ProductFormatRepository;
import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.application.port.driving.ManageProductFormatsUseCase;
import com.supplynet.product.application.port.driving.ProductFormatCommand;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.ConflictException;
import com.supplynet.shared.domain.NotFoundException;
import com.supplynet.shared.domain.Versions;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class ProductFormatService implements ManageProductFormatsUseCase {

    private final ProductRepository products;
    private final ProductFormatRepository formats;

    @Override
    @Transactional(readOnly = true)
    public List<ProductFormat> list(long productId) {
        requireProduct(productId);
        return formats.findByProduct(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductFormat get(long productId, long id) {
        return formats.findById(productId, id).orElseThrow(() -> new NotFoundException("Format", id));
    }

    @Override
    public ProductFormat create(long productId, ProductFormatCommand command) {
        requireProduct(productId);
        requireFreeCode(productId, command.code());
        requireFreeGtin(command.gtin());
        return formats.save(command.toProductFormat(null, null, productId));
    }

    @Override
    public ProductFormat update(long productId, long id, ProductFormatCommand command) {
        ProductFormat current = get(productId, id);
        Versions.requireCurrent(command.version(), current.version());
        if (!command.code().equals(current.code())) {
            requireFreeCode(productId, command.code());
        }
        if (command.gtin() != null && !command.gtin().equals(current.gtin())) {
            requireFreeGtin(command.gtin());
        }
        return formats.save(command.toProductFormat(id, current.version(), productId));
    }

    @Override
    public void delete(long productId, long id) {
        get(productId, id);
        formats.delete(id);
    }

    private void requireProduct(long productId) {
        if (products.findById(productId).isEmpty()) {
            throw new NotFoundException("Product", productId);
        }
    }

    private void requireFreeCode(long productId, Code code) {
        if (formats.existsByCode(productId, code)) {
            throw new ConflictException("DUPLICATE_CODE", "The product already has a format with code " + code);
        }
    }

    private void requireFreeGtin(Gtin gtin) {
        if (gtin != null && formats.existsByGtin(gtin)) {
            throw new ConflictException("DUPLICATE_GTIN", "Another format already has GTIN " + gtin);
        }
    }
}
