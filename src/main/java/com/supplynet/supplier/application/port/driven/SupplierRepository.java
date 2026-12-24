package com.supplynet.supplier.application.port.driven;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.Code;
import com.supplynet.supplier.domain.Supplier;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SupplierRepository {

    /** Sorted by code. Null filters match everything. */
    PageResult<Supplier> find(String text, Boolean active, PageQuery page);

    Optional<Supplier> findById(long id);

    boolean existsByCode(Code code);

    /** Inserts when the id is null; otherwise updates. */
    Supplier save(Supplier supplier);

    /** Same as save, for many at once. */
    void saveAll(List<Supplier> suppliers);

    List<Supplier> findByCodes(Collection<Code> codes);

    void delete(long id);
}
