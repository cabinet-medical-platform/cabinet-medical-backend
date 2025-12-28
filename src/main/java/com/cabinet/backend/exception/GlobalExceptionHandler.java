package com.cabinet.backend.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiException> handleRuntime(RuntimeException ex) {
        ApiException api = new ApiException(ex.getMessage(), 400);
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CabinetInactiveException.class)
    public ResponseEntity<java.util.Map<String, String>> handleCabinetInactive(CabinetInactiveException ex) {
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("code", "CABINET_INACTIVE");
        response.put("message", ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
}

