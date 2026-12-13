package com.fintrack.common.dto;

import java.time.Instant;
import java.util.List;

public record ApiResponse(
        boolean success,
        String message,
        Object data,
        List<ErrorDetail> errors,
        Instant timestamp
) {
    public ApiResponse(boolean success, String message, Object data) {
        this(success, message, data, null, Instant.now());
    }

    public ApiResponse(boolean success, String message, Object data, List<ErrorDetail> errors) {
        this(success, message, data, errors, Instant.now());
    }

    public static ApiResponse success(String message, Object data) {
        return new ApiResponse(true, message, data);
    }

    public static ApiResponse success(String message) {
        return new ApiResponse(true, message, null);
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(false, message, null);
    }

    public static ApiResponse validationError(String message, List<ErrorDetail> errors) {
        return new ApiResponse(false, message, null, errors);
    }

    public record ErrorDetail(String field, String message) {}
}
