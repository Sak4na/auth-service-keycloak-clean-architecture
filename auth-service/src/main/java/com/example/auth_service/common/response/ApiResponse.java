package com.example.auth_service.common.response;

import org.springframework.http.HttpStatus;

public record ApiResponse<T>(
        T data,
        String message,
        Integer status
) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(
                data,
                message,
                HttpStatus.OK.value()
        );
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        return new ApiResponse<>(
                data,
                message,
                HttpStatus.CREATED.value()
        );
    }

    public static ApiResponse<ApiErrorResponse> error(String message, HttpStatus status) {
        return new ApiResponse<>(
                ApiErrorResponse.of(message),
                message,
                status.value()
        );
    }

    public static ApiResponse<ApiErrorResponse> error(ApiErrorResponse error, HttpStatus status) {
        String message = error.getMessage();
        return new ApiResponse<>(
                error,
                message,
                status.value()
        );
    }
}
