package com.swiftvalidator.validation.core;

import java.time.Clock;
import java.util.Map;

public record ValidationContext(
        String correlationId,
        String validationProfile,
        boolean stopOnFatal,
        Map<String, String> artifactVersions,
        Clock clock
) {
}
