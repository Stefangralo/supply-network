package com.supplynet.product.application.port.driven;

import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.domain.Code;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductFormatRepository {

    /** Sorted by base units, then by code. */
    List<ProductFormat> findByProduct(long productId);

    Optional<ProductFormat> findById(long productId, long id);

    boolean existsByCode(long productId, Code code);

    boolean existsByGtin(Gtin gtin);

    /** Inserts when the id is null; otherwise updates. */
    ProductFormat save(ProductFormat format);

    /** Same as save, for many at once. */
    void saveAll(List<ProductFormat> formats);

    List<ProductFormat> findByProducts(Collection<Long> productIds);

    List<ProductFormat> findByGtins(Collection<Gtin> gtins);

    void delete(long id);
}
