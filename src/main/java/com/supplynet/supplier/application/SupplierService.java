package com.supplynet.supplier.application;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.domain.ConflictException;
import com.supplynet.shared.domain.NotFoundException;
import com.supplynet.shared.domain.Versions;
import com.supplynet.supplier.application.port.driven.SupplierRepository;
import com.supplynet.supplier.application.port.driving.ManageSuppliersUseCase;
import com.supplynet.supplier.application.port.driving.SupplierCommand;
import com.supplynet.supplier.domain.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class SupplierService implements ManageSuppliersUseCase {

    private final SupplierRepository suppliers;

    @Override
    @Transactional(readOnly = true)
    public PageResult<Supplier> list(String text, Boolean active, PageQuery page) {
        return suppliers.find(text, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public Supplier get(long id) {
        return suppliers.findById(id).orElseThrow(() -> new NotFoundException("Supplier", id));
    }

    @Override
    public Supplier create(SupplierCommand command) {
        requireFreeCode(command);
        return suppliers.save(command.toSupplier(null, null));
    }

    @Override
    public Supplier update(long id, SupplierCommand command) {
        Supplier current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        if (!current.code().equals(command.code())) {
            requireFreeCode(command);
        }
        return suppliers.save(command.toSupplier(id, current.version()));
    }

    @Override
    public void delete(long id) {
        get(id);
        suppliers.delete(id);
    }

    private void requireFreeCode(SupplierCommand command) {
        if (suppliers.existsByCode(command.code())) {
            throw new ConflictException("DUPLICATE_CODE",
                    "There is already a supplier with code " + command.code());
        }
    }
}
