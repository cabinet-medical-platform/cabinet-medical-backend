package com.cabinet.backend.exception;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class ApiException {
    private String message;
    private int status;

    public ApiException() {}
    public ApiException(String message, int status) {
        this.message = message;
        this.status = status;
    }
}

