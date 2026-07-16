package com.swiftvalidator.rules.engine;

import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.RuleSeverity;

public record ValidationRule(
        String ruleCode,
        String ruleName,
        MessageStandard messageStandard,
        String messageFamily,
        String messageType,
        String messageVersion,
        RuleCategory category,
        RuleSeverity severity,
        int executionOrder,
        RuleCondition condition,
        RuleCondition validation,
        RuleErrorDefinition error,
        boolean active,
        String version
) {
}
