package com.hrs.common.response;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hrs.common.correlation.CorrelationContext;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;
    private final ErrorDetails error;
    private final String correlationId;
    private final Instant timestamp;

    // Static factory methods using the builder internally
    // Keeps call sites clean — services never call builder directly
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .correlationId(CorrelationContext.getCorrelationId())
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .correlationId(CorrelationContext.getCorrelationId())
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .correlationId(CorrelationContext.getCorrelationId())
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> failure(ErrorDetails error) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(error)
                .correlationId(CorrelationContext.getCorrelationId())
                .timestamp(Instant.now())
                .build();
    }
}
