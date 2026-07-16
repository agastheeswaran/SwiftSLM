package com.swiftvalidator.rules.engine.executor;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.rules.engine.FieldValueResolver;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.ValidationRuleExecutor;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.math.BigInteger;
import java.util.List;

public class FinancialIdentifierRuleExecutor extends AbstractRuleExecutor implements ValidationRuleExecutor {

    @Override
    RuleCategory category() {
        return RuleCategory.CHECKSUM;
    }

    @Override
    public boolean supports(ValidationRule rule) {
        return switch (rule.validation().operator()) {
            case BIC_VALID, IBAN_VALID, ISIN_VALID, CHECKSUM_VALID -> true;
            default -> false;
        };
    }

    @Override
    public List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context) {
        String value = String.valueOf(FieldValueResolver.resolve(message, rule.validation().field()));
        boolean ok = switch (rule.validation().operator()) {
            case BIC_VALID -> value.matches("[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?");
            case IBAN_VALID -> iban(value);
            case ISIN_VALID -> value.matches("[A-Z]{2}[A-Z0-9]{9}[0-9]");
            case CHECKSUM_VALID -> value != null && !value.isBlank();
            default -> true;
        };
        return ok ? List.of() : error(rule, rule.validation().field(), ValidationStage.CHECKSUM);
    }

    private boolean iban(String iban) {
        if (iban == null || !iban.matches("[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}")) {
            return false;
        }
        String rearranged = iban.substring(4) + iban.substring(0, 4);
        StringBuilder numeric = new StringBuilder();
        for (char ch : rearranged.toCharArray()) {
            numeric.append(Character.isDigit(ch) ? ch - '0' : ch - 'A' + 10);
        }
        return new BigInteger(numeric.toString()).mod(BigInteger.valueOf(97)).intValue() == 1;
    }
}
