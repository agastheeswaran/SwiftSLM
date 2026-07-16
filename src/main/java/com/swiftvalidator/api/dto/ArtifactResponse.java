package com.swiftvalidator.api.dto;

import java.time.OffsetDateTime;

public record ArtifactResponse(String id, String code, String status, String version, String actor, OffsetDateTime updatedAt) {
}
