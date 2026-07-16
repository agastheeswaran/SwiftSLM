package com.swiftvalidator.exception;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String errorCode,
        String message,
        String correlationId,
        List<ApiFieldError> details
) {
}
