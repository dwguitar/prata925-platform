package com.prata925.domain.exception;

public class BadRequestException extends DomainException {
    public BadRequestException(String message) {
        super("BAD_REQUEST", message);
    }
}
