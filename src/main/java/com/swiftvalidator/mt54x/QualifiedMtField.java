package com.swiftvalidator.mt54x;

import java.util.Map;

public record QualifiedMtField(
        String tag,
        String option,
        String qualifier,
        String dataSourceScheme,
        String rawValue,
        Map<String, String> components,
        String sequenceName,
        Integer occurrence
) {
}
