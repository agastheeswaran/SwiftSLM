package com.swiftvalidator.api.dto;

import java.util.Set;

public record ReferenceDataRequest(String setName, Set<String> values, String actor) {
}
