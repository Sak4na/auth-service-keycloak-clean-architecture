package com.example.auth_service.common.response;

import java.time.Instant;

public class ApiErrorResponse {

    private final String message;
    private final Instant timestamp;
    private final String errorType;
    private final String detail;

    private ApiErrorResponse(String message, Instant timestamp, String errorType, String detail) {
        this.message = message;
        this.timestamp = timestamp;
        this.errorType = errorType;
        this.detail = detail;
    }

    public static ApiErrorResponse of(String message) {
        return new ApiErrorResponse(message, Instant.now(), null, null);
    }

    public static ApiErrorResponse of(String message, Instant timestamp) {
        return new ApiErrorResponse(message, timestamp, null, null);
    }

    public static ApiErrorResponse of(String message, String errorType, String detail) {
        return new ApiErrorResponse(message, Instant.now(), errorType, detail);
    }

    public static ApiErrorResponse of(String message, Instant timestamp, String errorType, String detail) {
        return new ApiErrorResponse(message, timestamp, errorType, detail);
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getDetail() {
        return detail;
    }
}
