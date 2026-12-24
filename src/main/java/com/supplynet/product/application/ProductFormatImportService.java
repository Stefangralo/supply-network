package com.supplynet.product.application;

import com.supplynet.product.application.port.driven.ProductFormatRepository;
import com.supplynet.product.application.port.driven.ProductRepository;
import com.supplynet.product.application.port.driving.ImportProductFormatsUseCase;
import com.supplynet.product.application.port.driving.ProductFormatCommand;
import com.supplynet.product.application.port.driving.ProductFormatImport;
import com.supplynet.product.domain.Gtin;
import com.supplynet.product.domain.Product;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.shared.application.imports.ImportPlan;
import com.supplynet.shared.application.imports.ImportReport;
import com.supplynet.shared.application.imports.ImportRow;
import com.supplynet.shared.domain.Code;
import com.supplynet.shared.domain.ConflictException;
import com.supplynet.shared.domain.InvalidDataException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class ProductFormatImportService implements ImportProductFormatsUseCase {

    private final ProductRepository products;
    private final ProductFormatRepository formats;

    @Override
    public ImportReport importAll(List<ImportRow<ProductFormatImport>> rows, boolean dryRun) {
        List<ImportRow<Target>> targets = withUniqueGtins(withProducts(rows));
        Map<Key, ProductFormat> stored = formats.findByProducts(valid(targets, Target::productId)).stream()
                .collect(Collectors.toMap(Key::of, Function.identity()));
        return ImportPlan.of(targets, Target::key, stored, ProductFormatImportService::build)
                .run(dryRun, formats::saveAll);
    }

    private List<ImportRow<Target>> withProducts(List<ImportRow<ProductFormatImport>> rows) {
        Map<Code, Long> productIds = products.findBySkus(valid(rows, ProductFormatImport::sku)).stream()
                .collect(Collectors.toMap(Product::sku, Product::id));
        return rows.stream()
                .map(row -> row.then(value -> {
                    Long productId = productIds.get(value.sku());
                    if (productId == null) {
                        throw new InvalidDataException("UNKNOWN_PRODUCT", "There is no product " + value.sku());
                    }
                    return new Target(productId, value.format());
                }))
                .toList();
    }

    /** A GTIN cannot move from one stored format to another in a single file. */
    private List<ImportRow<Target>> withUniqueGtins(List<ImportRow<Target>> rows) {
        Map<Gtin, Key> owners = formats.findByGtins(valid(rows, target -> target.format().gtin())).stream()
                .collect(Collectors.toMap(ProductFormat::gtin, Key::of));
        Set<Gtin> seen = new HashSet<>();
        return rows.stream()
                .map(row -> row.then(target -> {
                    Gtin gtin = target.format().gtin();
                    if (gtin != null && (!seen.add(gtin)
                            || !owners.getOrDefault(gtin, target.key()).equals(target.key()))) {
                        throw new ConflictException("DUPLICATE_GTIN", "Another format already has GTIN " + gtin);
                    }
                    return target;
                }))
                .toList();
    }

    private static <T, R> List<R> valid(List<ImportRow<T>> rows, Function<T, R> property) {
        return rows.stream()
                .filter(ImportRow::valid)
                .map(row -> property.apply(row.value()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private static ProductFormat build(Target target, ProductFormat stored) {
        return stored == null
                ? target.format().toProductFormat(null, null, target.productId())
                : target.format().toProductFormat(stored.id(), stored.version(), target.productId());
    }

    private record Key(long productId, Code code) {

        static Key of(ProductFormat format) {
            return new Key(format.productId(), format.code());
        }
    }

    private record Target(long productId, ProductFormatCommand format) {

        Key key() {
            return new Key(productId, format.code());
        }
    }
}
