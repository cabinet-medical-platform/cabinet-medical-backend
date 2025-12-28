package com.cabinet.backend.exception;

public class CabinetInactiveException extends RuntimeException {
    public CabinetInactiveException(String message) {
        super(message);
    }
}
