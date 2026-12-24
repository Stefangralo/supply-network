package com.supplynet.supplier.application;

import com.supplynet.supplier.application.port.driven.SupplierRepository;
import com.supplynet.supplier.application.port.driving.ImportSuppliersUseCase;
import com.supplynet.supplier.application.port.driving.SupplierCommand;
import com.supplynet.supplier.domain.Supplier;
import com.supplynet.shared.application.imports.ImportPlan;
import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.shared.domain.Code;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class SupplierImportService implements ImportSuppliersUseCase {

    private final SupplierRepository suppliers;

    @Override
    public ImportReport importAll(List<ImportRow<SupplierCommand>> rows, boolean dryRun) {
        List<Code> codes = rows.stream().filter(ImportRow::valid).map(row -> row.value().code()).distinct().toList();
        Map<Code, Supplier> stored = suppliers.findByCodes(codes).stream()
                .collect(Collectors.toMap(Supplier::code, Function.identity()));
        return ImportPlan.of(rows, SupplierCommand::code, stored, SupplierImportService::build)
                .run(dryRun, suppliers::saveAll);
    }

    private static Supplier build(SupplierCommand command, Supplier stored) {
        return stored == null
                ? command.toSupplier(null, null)
                : command.toSupplier(stored.id(), stored.version());
    }
}
