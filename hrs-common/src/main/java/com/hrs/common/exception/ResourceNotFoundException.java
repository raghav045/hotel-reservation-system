package com.hrs.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends HotelException {
    public ResourceNotFoundException(String resource, String id) {
        super(
                resource.toUpperCase() + "_NOT_FOUND",
                resource + " not found with id: " + id,
                HttpStatus.NOT_FOUND);
    }
}
