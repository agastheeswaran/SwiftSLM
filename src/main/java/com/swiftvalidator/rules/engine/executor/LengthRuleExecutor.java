package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.RuleOperator;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.util.List;

public class LengthRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.LENGTH;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return categoryMatches(rule);
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        Object value = FieldValueResolver.resolve(message, rule.validation().field());
        int length = value == null ? 0 : value.toString().length();
        int expected = Integer.parseInt(rule.validation().value());
        RuleOperator operator = rule.validation().operator();
        boolean ok = switch (operator) {
            case MIN_LENGTH -> length >= expected;
            case MAX_LENGTH -> length <= expected;
            case EXACT_LENGTH -> length == expected;
            default -> true;
        };
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.LENGTH);
    }
}
