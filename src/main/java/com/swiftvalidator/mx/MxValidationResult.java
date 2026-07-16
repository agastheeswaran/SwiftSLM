package com.swiftvalidator.mx;

import java.util.List;

public record MxValidationResult(String messageIdentifier, String namespace, boolean valid, List<String> errors) {
}
