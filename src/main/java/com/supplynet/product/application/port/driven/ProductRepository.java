package com.supplynet.product.application.port.driven;

import com.supplynet.product.domain.Product;
import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    /** Sorted by sku. Null filters match everything. */
    PageResult<Product> find(String text, Boolean active, PageQuery page);

    Optional<Product> findById(long id);

    boolean existsBySku(Code sku);

    /** Inserts when the id is null; otherwise updates. */
    Product save(Product product);

    /** Same as save, for many at once. */
    void saveAll(List<Product> products);

    List<Product> findBySkus(Collection<Code> skus);

    /** Also deletes its formats. */
    void delete(long id);
}
