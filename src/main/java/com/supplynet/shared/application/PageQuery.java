package com.supplynet.shared.application;

import com.supplynet.shared.domain.InvalidDataException;

/** Pages start at 0. */
public record PageQuery(int page, int size) {

    private static final int MAX_SIZE = 200;

    public PageQuery {
        if (page < 0 || size < 1 || size > MAX_SIZE) {
            throw new InvalidDataException("INVALID_PAGE",
                    "page starts at 0 and size goes from 1 to " + MAX_SIZE);
        }
    }
}
