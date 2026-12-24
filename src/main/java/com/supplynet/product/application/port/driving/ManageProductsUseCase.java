package com.supplynet.product.application.port.driving;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;

public interface ManageProductsUseCase {

    PageResult<Product> list(String text, Boolean active, PageQuery page);

    Product get(long id);

    Product create(ProductCommand command);

    Product update(long id, ProductCommand command);

    void delete(long id);
}
