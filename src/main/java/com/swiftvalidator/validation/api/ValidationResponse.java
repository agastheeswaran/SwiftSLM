package com.swiftvalidator.validation.api;

import com.swiftvalidator.common.ValidationStatus;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public record ValidationResponse(
        String validationId,
        String requestId,
        ValidationStatus status,
        List<ValidationError> errors,
        List<ValidationError> warnings,
        Map<String, String> artifactVersions,
        OffsetDateTime validatedAt
) {
}
