package com.supplynet.shared.adapter.driven.persistence;

import com.supplynet.shared.application.PageQuery;
import com.supplynet.shared.application.PageResult;
import jakarta.persistence.criteria.Predicate;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

/** Building blocks for lists. A filter without a value matches everything. */
public final class Queries {

    private Queries() {
    }

    public static <E> Specification<E> equal(String attribute, Object value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.equal(root.get(attribute), value);
    }

    /** Case-insensitive "contains" on any of the attributes. */
    public static <E> Specification<E> contains(String text, String... attributes) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
            return cb.or(Arrays.stream(attributes)
                    .map(attribute -> cb.like(cb.lower(root.<String>get(attribute)), pattern, '\\'))
                    .toArray(Predicate[]::new));
        };
    }

    public static Pageable pageable(PageQuery page, String sortAttribute) {
        return PageRequest.of(page.page(), page.size(), Sort.by(sortAttribute));
    }

    public static <E, T> PageResult<T> result(Page<E> page, Function<E, T> mapper) {
        return new PageResult<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
