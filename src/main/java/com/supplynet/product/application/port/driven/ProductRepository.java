package com.supplynet.product.application.port.driven;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import java.util.Optional;

public interface ProductRepository {

    /** Sorted by sku. Null filters match everything. */
    PageResult<Product> find(String text, Boolean active, PageQuery page);

    Optional<Product> findById(long id);

    boolean existsBySku(Code sku);

    /** Inserts when the id is null; otherwise updates. */
    Product save(Product product);

    void delete(long id);
}
