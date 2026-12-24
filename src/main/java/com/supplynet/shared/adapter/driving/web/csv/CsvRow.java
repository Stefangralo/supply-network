package com.supplynet.shared.adapter.driving.web.csv;

import com.supplynet.shared.application.imports.RowError;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVRecord;

/** Reads the cells of a row by column name and remembers the ones that are wrong. Empty cells are null. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class CsvRow {

    @Getter
    private final int line;
    private final CSVRecord cells;
    @Getter(AccessLevel.PACKAGE)
    private final List<RowError> errors = new ArrayList<>();

    public String text(String column) {
        String text = cells.get(column).trim();
        return text.isEmpty() ? null : text;
    }

    public String requiredText(String column) {
        String text = text(column);
        if (text == null) {
            fail(column, "must not be empty");
        }
        return text;
    }

    public Integer integer(String column) {
        return parse(column, Integer::valueOf, "must be a whole number");
    }

    public Boolean bool(String column) {
        return parse(column, text -> switch (text.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(text);
        }, "must be true or false");
    }

    /** @param parser throws IllegalArgumentException when the text is wrong */
    public <T> T parse(String column, Function<String, T> parser, String message) {
        String text = text(column);
        if (text == null) {
            return null;
        }
        try {
            return parser.apply(text);
        } catch (IllegalArgumentException e) {
            fail(column, message);
            return null;
        }
    }

    void fail(String column, String message) {
        if (errors.stream().noneMatch(error -> column.equals(error.field()))) {
            errors.add(new RowError(line, column, "INVALID_FIELD", message));
        }
    }
}
