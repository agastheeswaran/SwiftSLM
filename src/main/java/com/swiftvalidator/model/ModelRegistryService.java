package com.swiftvalidator.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ModelRegistryService {

    private final Map<String, RegisteredModel> models = new LinkedHashMap<>();

    public synchronized RegisteredModel register(String modelName, String modelVersion, String checksum, String actor) {
        if (checksum == null || !checksum.matches("[A-Fa-f0-9]{64}")) {
            throw new IllegalArgumentException("Model checksum must be a 64-character SHA-256 hex value.");
        }
        RegisteredModel model = new RegisteredModel(UUID.randomUUID().toString(), modelName, modelVersion, checksum, "DRAFT", actor);
        models.put(model.id(), model);
        return model;
    }

    public synchronized RegisteredModel transition(String id, String status) {
        RegisteredModel current = require(id);
        RegisteredModel updated = new RegisteredModel(current.id(), current.modelName(), current.modelVersion(), current.checksum(), status, current.actor());
        models.put(id, updated);
        return updated;
    }

    public synchronized RegisteredModel active() {
        return models.values().stream().filter(model -> "ACTIVE".equals(model.status())).findFirst().orElse(null);
    }

    public synchronized RegisteredModel require(String id) {
        RegisteredModel model = models.get(id);
        if (model == null) {
            throw new IllegalArgumentException("Model not found: " + id);
        }
        return model;
    }

    public synchronized List<RegisteredModel> list() {
        return List.copyOf(models.values());
    }
}
