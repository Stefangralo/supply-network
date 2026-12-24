package com.supplynet.supplier.application.port.driven;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.supplier.domain.Supplier;
import java.util.Optional;

public interface SupplierRepository {

    /** Sorted by code. Null filters match everything. */
    PageResult<Supplier> find(String text, Boolean active, PageQuery page);

    Optional<Supplier> findById(long id);

    boolean existsByCode(Code code);

    /** Inserts when the id is null; otherwise updates. */
    Supplier save(Supplier supplier);

    void delete(long id);
}
