package com.supplynet.shared.application.imports;

import com.supplynet.shared.domain.DomainException;
import java.util.List;
import java.util.function.Function;

/** A line of the file: either its value or what is wrong with it. */
public record ImportRow<T>(int line, T value, List<RowError> errors) {

    public static <T> ImportRow<T> of(int line, T value) {
        return new ImportRow<>(line, value, List.of());
    }

    public static <T> ImportRow<T> failed(int line, List<RowError> errors) {
        return new ImportRow<>(line, null, errors);
    }

    public boolean valid() {
        return errors.isEmpty();
    }

    /** Applies the step to a valid row. A broken business rule becomes an error of the row. */
    public <R> ImportRow<R> then(Function<T, R> step) {
        if (!valid()) {
            return failed(line, errors);
        }
        try {
            return of(line, step.apply(value));
        } catch (DomainException e) {
            return failed(line, List.of(new RowError(line, null, e.getCode(), e.getMessage())));
        }
    }
}
