package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.ProductFormat;
import java.util.List;

public interface ManageProductFormatsUseCase {

    /** From the smallest to the largest. */
    List<ProductFormat> list(long productId);

    ProductFormat get(long productId, long id);

    ProductFormat create(long productId, ProductFormatCommand command);

    ProductFormat update(long productId, long id, ProductFormatCommand command);

    void delete(long productId, long id);
}
