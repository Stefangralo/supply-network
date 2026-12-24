package com.supplynet.shared.domain;

public class NotFoundException extends DomainException {

    public NotFoundException(String what, long id) {
        super("NOT_FOUND", what + " " + id + " does not exist");
    }
}
