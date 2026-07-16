package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.reference.ReferenceDataService;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.util.List;

public class ReferenceDataRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    private final ReferenceDataService referenceDataService;

    public ReferenceDataRuleExecutor(ReferenceDataService referenceDataService) {
        this.referenceDataService = referenceDataService;
    }

    @Override
    RuleCategory category() {
        return RuleCategory.REFERENCE_DATA;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return categoryMatches(rule) || rule.category() == RuleCategory.CODE_LIST;
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        Object value = FieldValueResolver.resolve(message, rule.validation().field());
        boolean ok = value != null && referenceDataService.contains(rule.validation().value(), value.toString());
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.REFERENCE_DATA);
    }
}
