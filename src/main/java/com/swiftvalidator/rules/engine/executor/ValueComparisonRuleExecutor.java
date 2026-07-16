package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class ValueComparisonRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.BUSINESS;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return rule.category() == RuleCategory.BUSINESS || rule.category() == RuleCategory.CONDITIONAL;
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        Object actual = FieldValueResolver.resolve(message, rule.validation().field());
        String expected = rule.validation().value();
        boolean ok = switch (rule.validation().operator()) {
            case EQUALS -> Objects.equals(string(actual), expected);
            case NOT_EQUALS -> !Objects.equals(string(actual), expected);
            case GREATER_THAN -> number(actual).compareTo(new BigDecimal(expected)) > 0;
            case GREATER_THAN_OR_EQUAL -> number(actual).compareTo(new BigDecimal(expected)) >= 0;
            case LESS_THAN -> number(actual).compareTo(new BigDecimal(expected)) < 0;
            case LESS_THAN_OR_EQUAL -> number(actual).compareTo(new BigDecimal(expected)) <= 0;
            case IN -> rule.validation().values() != null && rule.validation().values().contains(string(actual));
            case NOT_IN -> rule.validation().values() == null || !rule.validation().values().contains(string(actual));
            default -> true;
        };
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.BUSINESS);
    }

    private String string(Object value) {
        return value == null ? null : value.toString();
    }

    private BigDecimal number(Object value) {
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }
}
