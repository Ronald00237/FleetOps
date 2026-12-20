package com.ronald.fleetops.shared.api;

import java.time.Instant;
import java.util.Map;

public record ValidationErrorResponse(
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors,
        String path,
        Instant timestamp
) {

    public ValidationErrorResponse(
            int status,
            String error,
            String message,
            Map<String, String> fieldErrors,
            String path
    ) {
        this(status, error, message, fieldErrors, path, Instant.now());
    }
}