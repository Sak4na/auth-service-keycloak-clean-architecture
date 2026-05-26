package com.example.auth_service.controller.advice;

import com.example.auth_service.application.exception.KeycloakConflictException;
import com.example.auth_service.application.exception.KeycloakException;
import com.example.auth_service.application.exception.KeycloakUnauthorizedException;
import com.example.auth_service.application.exception.InvalidCredentialsException;
import com.example.auth_service.common.response.ApiErrorResponse;
import com.example.auth_service.common.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(KeycloakConflictException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleConflict(KeycloakConflictException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), ex);
    }

    @ExceptionHandler(KeycloakUnauthorizedException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleKeycloakUnauthorized(KeycloakUnauthorizedException ex) {
        return buildError(HttpStatus.BAD_GATEWAY, ex.getMessage(), ex);
    }

    @ExceptionHandler(KeycloakException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleKeycloak(KeycloakException ex) {
        String message = ex.getMessage() != null && !ex.getMessage().isBlank()
                ? ex.getMessage()
                : "Keycloak error";
        return buildError(HttpStatus.BAD_GATEWAY, message, ex);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage(), ex);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + " " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return buildError(HttpStatus.BAD_REQUEST, message, ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleConstraintViolation(ConstraintViolationException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleNotReadable(HttpMessageNotReadableException ex) {
        String detail = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        ApiErrorResponse error = ApiErrorResponse.of(
                "Malformed JSON or invalid field type",
                Instant.now(),
                ex.getClass().getSimpleName(),
                detail
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String detail = "Parameter '" + ex.getName() + "' should be " + ex.getRequiredType();
        ApiErrorResponse error = ApiErrorResponse.of(
                "Invalid parameter type",
                Instant.now(),
                ex.getClass().getSimpleName(),
                detail
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error, HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleNoHandler(NoHandlerFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Not Found", ex);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleNoResource(NoResourceFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "Not Found", ex);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleResponseStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String message = ex.getReason() != null ? ex.getReason() : status.getReasonPhrase();
        return buildError(status, message, ex);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleDataIntegrity(DataIntegrityViolationException ex) {
        String detail = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        ApiErrorResponse error = ApiErrorResponse.of(
                "Data integrity violation",
                Instant.now(),
                ex.getClass().getSimpleName(),
                detail
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(error, HttpStatus.CONFLICT));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ApiErrorResponse>> handleUnexpected(Exception ex) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", ex);
    }

    private ResponseEntity<ApiResponse<ApiErrorResponse>> buildError(HttpStatus status, String message, Exception ex) {
        ApiErrorResponse error = ApiErrorResponse.of(
                message,
                Instant.now(),
                ex.getClass().getSimpleName(),
                ex.getMessage()
        );
        return ResponseEntity.status(status).body(ApiResponse.error(error, status));
    }
}
