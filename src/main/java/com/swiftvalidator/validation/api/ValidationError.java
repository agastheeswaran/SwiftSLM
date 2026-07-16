package com.swiftvalidator.validation.api;

import com.swiftvalidator.common.ErrorSource;
import com.swiftvalidator.common.RuleSeverity;
import com.swiftvalidator.common.ValidationStage;
import java.math.BigDecimal;

public record ValidationError(
        String code,
        String message,
        String fieldPath,
        ValidationStage stage,
        ErrorSource source,
        RuleSeverity severity,
        String ruleCode,
        String suggestion,
        boolean aiGenerated,
        BigDecimal confidence,
        String modelVersion
) {
}
