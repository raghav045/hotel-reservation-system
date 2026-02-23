package com.hrs.common.response;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDetails {

        private final String code;
        private final String message;
        private final Map<String, String> fieldErrors;
        private final String path;

        public static ErrorDetails of(String code,
                        String message,
                        String path) {
                return ErrorDetails.builder()
                                .code(code)
                                .message(message)
                                .path(path)
                                .build();
        }

        public static ErrorDetails validation(
                        Map<String, String> fieldErrors,
                        String path) {
                return ErrorDetails.builder()
                                .code("VALIDATION_FAILED")
                                .message("Request validation failed")
                                .fieldErrors(fieldErrors)
                                .path(path)
                                .build();
        }
}
