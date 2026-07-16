package com.swiftvalidator.api.dto;

public record ModelRegistrationRequest(String modelName, String modelVersion, String checksum, String actor) {
}
