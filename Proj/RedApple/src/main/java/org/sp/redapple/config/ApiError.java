package org.sp.redapple.config;

import java.time.Instant;

public record ApiError(int status, String error, Instant timestamp) {

    public static ApiError of(int status, String message) {
        return new ApiError(status, message, Instant.now());
    }
}
