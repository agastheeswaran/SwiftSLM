package com.swiftvalidator.rules.engine;

import com.swiftvalidator.common.RuleOperator;
import java.util.List;

public record RuleCondition(
        String field,
        RuleOperator operator,
        String value,
        String compareToField,
        List<String> values
) {
}
