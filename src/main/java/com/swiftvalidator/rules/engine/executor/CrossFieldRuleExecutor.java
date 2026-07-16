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
import java.util.Objects;

public class CrossFieldRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.CROSS_FIELD;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return categoryMatches(rule);
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        Object left = FieldValueResolver.resolve(message, rule.validation().field());
        Object right = FieldValueResolver.resolve(message, rule.validation().compareToField());
        boolean ok = switch (rule.validation().operator()) {
            case FIELD_EQUALS_FIELD -> Objects.equals(left, right);
            case FIELD_NOT_EQUALS_FIELD -> !Objects.equals(left, right);
            default -> true;
        };
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.CROSS_FIELD);
    }
}
