package com.swiftvalidator.mx;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class SchemaRegistryService {

    private final Map<String, RegisteredSchema> schemas = new LinkedHashMap<>();

    public synchronized RegisteredSchema register(String messageIdentifier, String version, String namespace, String xsdContent, String uploadedBy) {
        RegisteredSchema schema = new RegisteredSchema(UUID.randomUUID().toString(), messageIdentifier, version, namespace, xsdContent, "SUBMITTED", uploadedBy);
        schemas.put(schema.id(), schema);
        return schema;
    }

    public synchronized RegisteredSchema activate(String id) {
        RegisteredSchema current = require(id);
        RegisteredSchema active = new RegisteredSchema(current.id(), current.messageIdentifier(), current.version(), current.namespace(), current.xsdContent(), "ACTIVE", current.uploadedBy());
        schemas.put(id, active);
        return active;
    }

    public synchronized RegisteredSchema require(String id) {
        RegisteredSchema schema = schemas.get(id);
        if (schema == null) {
            throw new IllegalArgumentException("Schema not found: " + id);
        }
        return schema;
    }

    public synchronized List<RegisteredSchema> list() {
        return List.copyOf(schemas.values());
    }
}
