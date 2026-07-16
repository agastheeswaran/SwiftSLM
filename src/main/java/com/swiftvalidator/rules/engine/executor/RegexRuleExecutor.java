package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.util.List;

public class RegexRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.REGEX;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return rule.category() == RuleCategory.REGEX || rule.category() == RuleCategory.FORMAT;
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        Object value = FieldValueResolver.resolve(message, rule.validation().field());
        if (value == null || rule.validation().value() == null || !value.toString().matches(rule.validation().value())) {
            return error(rule, rule.validation().field(), ValidationStage.FORMAT);
        }
        return List.of();
    }
}
