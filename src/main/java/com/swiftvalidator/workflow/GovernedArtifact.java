package com.swiftvalidator.workflow;

import java.time.OffsetDateTime;

public record GovernedArtifact(
        String id,
        String code,
        String payload,
        String version,
        String maker,
        String checker,
        WorkflowStatus status,
        OffsetDateTime updatedAt
) {
}
