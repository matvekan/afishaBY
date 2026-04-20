package com.matvekan.afishaby.common.error;

import java.time.LocalDateTime;

public record ApiErrorResponse(
    String message,
    String error,
    LocalDateTime timestamp
) {
}
