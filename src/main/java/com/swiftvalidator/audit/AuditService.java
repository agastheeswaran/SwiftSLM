package com.swiftvalidator.audit;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final List<AuditEvent> events = new ArrayList<>();

    public synchronized AuditEvent record(String eventType, String entityType, String entityId, String actor, String result, String reason) {
        AuditEvent event = new AuditEvent(UUID.randomUUID().toString(), eventType, entityType, entityId, actor,
                OffsetDateTime.now(), UUID.randomUUID().toString(), result, reason, Map.of());
        events.add(event);
        return event;
    }

    public synchronized List<AuditEvent> list() {
        return List.copyOf(events);
    }
}
