package com.swiftvalidator.integration;

import com.swiftvalidator.audit.AuditService;
import org.springframework.stereotype.Service;

@Service
public class KafkaEventPublisher {

    private final AuditService auditService;

    public KafkaEventPublisher(AuditService auditService) {
        this.auditService = auditService;
    }

    public void publish(String topic, String key, String payload) {
        auditService.record("KAFKA_EVENT_PUBLISHED", "KAFKA_TOPIC", topic, key, "SUCCESS", "payloadHash=" + Integer.toHexString(payload.hashCode()));
    }
}
