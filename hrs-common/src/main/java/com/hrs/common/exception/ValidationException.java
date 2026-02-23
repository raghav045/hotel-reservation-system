package com.hrs.common.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

public class ValidationException extends HotelException {
    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super("VALIDATION_FAILED",
                "Request validation failed",
                HttpStatus.BAD_REQUEST);
        this.fieldErrors = fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
