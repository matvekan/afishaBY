package com.matvekan.afishaby.common.error;

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
