package com.hrs.common.exception;

import com.hrs.common.response.ApiResponse;
import com.hrs.common.response.ErrorDetails;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

        // Handle our custom exceptions
        @ExceptionHandler(HotelException.class)
        public ResponseEntity<ApiResponse<Void>> handleHotelException(
                        HotelException ex, HttpServletRequest request) {

                log.error("Business exception: code={} message={} path={}",
                                ex.getErrorCode(), ex.getMessage(), request.getRequestURI());

                return ResponseEntity
                                .status(ex.getHttpStatus())
                                .body(ApiResponse.failure(
                                                ErrorDetails.of(ex.getErrorCode(),
                                                                ex.getMessage(),
                                                                request.getRequestURI())));
        }

        // Handle validation exceptions from @Valid
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<Void>> handleValidationException(
                        MethodArgumentNotValidException ex,
                        HttpServletRequest request) {

                Map<String, String> fieldErrors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .collect(Collectors.toMap(
                                                FieldError::getField,
                                                error -> Objects.requireNonNullElse(
                                                                error.getDefaultMessage(), "Invalid value"),
                                                (existing, replacement) -> existing));

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.failure(
                                                ErrorDetails.validation(fieldErrors,
                                                                request.getRequestURI())));
        }

        // Handle unexpected exceptions with out leaking internal error details
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> handleGenericException(
                        Exception ex, HttpServletRequest request) {

                log.error("Unexpected error at path={}", request.getRequestURI(), ex);

                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.failure(
                                                ErrorDetails.of("INTERNAL_ERROR",
                                                                "An unexpected error occurred",
                                                                request.getRequestURI())));
        }
}
