package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class DateRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.CROSS_FIELD;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return switch (rule.validation().operator()) {
            case DATE_BEFORE, DATE_AFTER, DATE_NOT_IN_PAST -> true;
            default -> false;
        };
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        LocalDate actual = date(FieldValueResolver.resolve(message, rule.validation().field()));
        LocalDate compare = rule.validation().compareToField() == null
                ? LocalDate.now(context == null ? Clock.systemUTC() : context.clock())
                : date(FieldValueResolver.resolve(message, rule.validation().compareToField()));
        boolean ok = switch (rule.validation().operator()) {
            case DATE_BEFORE -> actual != null && compare != null && actual.isBefore(compare);
            case DATE_AFTER -> actual != null && compare != null && actual.isAfter(compare);
            case DATE_NOT_IN_PAST -> actual != null && !actual.isBefore(compare);
            default -> true;
        };
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.CROSS_FIELD);
    }

    private LocalDate date(Object value) {
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        return value == null ? null : LocalDate.parse(value.toString());
    }
}
