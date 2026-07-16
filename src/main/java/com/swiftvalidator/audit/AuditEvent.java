package com.swiftvalidator.audit;

import java.time.OffsetDateTime;
import java.util.Map;

public record AuditEvent(
        String eventId,
        String eventType,
        String entityType,
        String entityId,
        String actor,
        OffsetDateTime timestamp,
        String correlationId,
        String result,
        String reason,
        Map<String, String> metadata
) {
}
