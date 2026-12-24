package com.supplynet.supplier.application.port.driving;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.supplier.domain.Supplier;

public interface ManageSuppliersUseCase {

    PageResult<Supplier> list(String text, Boolean active, PageQuery page);

    Supplier get(long id);

    Supplier create(SupplierCommand command);

    Supplier update(long id, SupplierCommand command);

    void delete(long id);
}
