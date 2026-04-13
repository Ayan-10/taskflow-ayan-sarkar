package com.taskflow.exception;

import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String error;
    private final Map<String, String> fields;

    public ApiException(HttpStatus status, String error) {
        this(status, error, Map.of());
    }

    public ApiException(HttpStatus status, String error, Map<String, String> fields) {
        super(error);
        this.status = status;
        this.error = error;
        this.fields = Map.copyOf(fields);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public Map<String, String> getFields() {
        return fields;
    }

    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "not found");
    }

    public static ApiException forbidden() {
        return new ApiException(HttpStatus.FORBIDDEN, "forbidden");
    }

    public static ApiException unauthenticated() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "unauthenticated");
    }

    public static ApiException invalidCredentials() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "invalid credentials");
    }

    public static ApiException conflict(String error) {
        return new ApiException(HttpStatus.CONFLICT, error);
    }

    public static ApiException validation(String field, String message) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put(field, message);
        return validation(fields);
    }

    public static ApiException validation(Map<String, String> fields) {
        return new ApiException(HttpStatus.BAD_REQUEST, "validation failed", fields);
    }
}
