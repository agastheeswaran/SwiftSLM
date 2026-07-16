package com.swiftvalidator.api.dto;

public record SchemaRegistrationRequest(String messageIdentifier, String version, String namespace, String xsdContent, String uploadedBy) {
}
