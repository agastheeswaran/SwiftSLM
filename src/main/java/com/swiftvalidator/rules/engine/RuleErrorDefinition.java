package com.swiftvalidator.rules.engine;

public record RuleErrorDefinition(
        String code,
        String message,
        String suggestion
) {
}
