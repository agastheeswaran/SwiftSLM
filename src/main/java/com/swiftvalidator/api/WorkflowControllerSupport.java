package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.ArtifactResponse;
import com.swiftvalidator.workflow.GovernedArtifact;

final class WorkflowControllerSupport {

    private WorkflowControllerSupport() {
    }

    static ArtifactResponse response(GovernedArtifact artifact) {
        return new ArtifactResponse(artifact.id(), artifact.code(), artifact.status().name(), artifact.version(), artifact.checker() == null ? artifact.maker() : artifact.checker(), artifact.updatedAt());
    }
}
