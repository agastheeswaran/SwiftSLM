package com.swiftvalidator.workflow;

import com.swiftvalidator.audit.AuditService;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class MakerCheckerService {

    private final AuditService auditService;
    private final Map<String, GovernedArtifact> artifacts = new LinkedHashMap<>();

    public MakerCheckerService(AuditService auditService) {
        this.auditService = auditService;
    }

    public synchronized GovernedArtifact create(String code, String payload, String actor) {
        GovernedArtifact artifact = new GovernedArtifact(UUID.randomUUID().toString(), code, payload, "1", actor, null, WorkflowStatus.DRAFT, OffsetDateTime.now());
        artifacts.put(artifact.id(), artifact);
        auditService.record("ARTIFACT_CREATED", "GOVERNED_ARTIFACT", artifact.id(), actor, "SUCCESS", code);
        return artifact;
    }

    public synchronized GovernedArtifact transition(String id, WorkflowStatus status, String actor, String reason) {
        GovernedArtifact current = require(id);
        if (status == WorkflowStatus.APPROVED && actor.equals(current.maker())) {
            throw new IllegalArgumentException("Maker cannot approve own artifact.");
        }
        GovernedArtifact updated = new GovernedArtifact(current.id(), current.code(), current.payload(), current.version(), current.maker(),
                status == WorkflowStatus.APPROVED ? actor : current.checker(), status, OffsetDateTime.now());
        artifacts.put(id, updated);
        auditService.record("ARTIFACT_" + status, "GOVERNED_ARTIFACT", id, actor, "SUCCESS", reason);
        return updated;
    }

    public synchronized GovernedArtifact require(String id) {
        GovernedArtifact artifact = artifacts.get(id);
        if (artifact == null) {
            throw new IllegalArgumentException("Artifact not found: " + id);
        }
        return artifact;
    }

    public synchronized List<GovernedArtifact> list() {
        return new ArrayList<>(artifacts.values());
    }
}
