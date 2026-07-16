package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.common.ErrorSource;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.validation.api.ValidationError;
import java.util.List;

abstract class AbstractRuleExecutor {

    abstract RuleCategory category();

    boolean categoryMatches(ValidationRule rule) {
        return rule.category() == category();
    }

    List<ValidationError> error(ValidationRule rule, String fieldPath, ValidationStage stage) {
        return List.of(new ValidationError(
                rule.error() == null ? rule.ruleCode() : rule.error().code(),
                rule.error() == null ? rule.ruleName() : rule.error().message(),
                fieldPath,
                stage,
                ErrorSource.RULE_ENGINE,
                rule.severity(),
                rule.ruleCode(),
                rule.error() == null ? null : rule.error().suggestion(),
                false,
                null,
                null
        ));
    }
}
