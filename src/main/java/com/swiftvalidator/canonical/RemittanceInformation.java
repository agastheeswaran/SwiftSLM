package com.swiftvalidator.canonical;

import java.util.List;

public record RemittanceInformation(
        String unstructured,
        List<String> structuredReferences
) {
}
