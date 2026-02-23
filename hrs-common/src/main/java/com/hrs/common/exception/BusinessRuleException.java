package com.hrs.common.exception;

import org.springframework.http.HttpStatus;

public class BusinessRuleException extends HotelException {
    public BusinessRuleException(String errorCode, String message) {
        super(errorCode, message, HttpStatus.UNPROCESSABLE_ENTITY);
    }
}
