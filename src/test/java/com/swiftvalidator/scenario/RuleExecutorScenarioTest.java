package com.swiftvalidator.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.audit.AuditService;
import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.RuleOperator;
import com.swiftvalidator.common.RuleSeverity;
import com.swiftvalidator.reference.ReferenceDataService;
import com.swiftvalidator.rules.engine.RuleCondition;
import com.swiftvalidator.rules.engine.RuleErrorDefinition;
import com.swiftvalidator.rules.engine.ValidationRule;
import com.swiftvalidator.rules.engine.executor.LengthRuleExecutor;
import com.swiftvalidator.rules.engine.executor.ReferenceDataRuleExecutor;
import com.swiftvalidator.rules.engine.executor.RegexRuleExecutor;
import com.swiftvalidator.rules.engine.executor.RequiredFieldRuleExecutor;
import com.swiftvalidator.rules.engine.executor.DateRuleExecutor;
import com.swiftvalidator.rules.engine.executor.FinancialIdentifierRuleExecutor;
import com.swiftvalidator.rules.engine.executor.ValueComparisonRuleExecutor;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RuleExecutorScenarioTest {

    @Test
    void requiredRegexLengthAndReferenceRulesExecute() {
        CanonicalSwiftMessage message = new CanonicalSwiftMessage("id", MessageStandard.MT, "PAYMENT", "MT103", "SR2026",
                "BANKBEBBXXX", "FOOBARXXXXX", "REF1", null, LocalDate.of(2026, 7, 17), "USD", new BigDecimal("100.00"), null, null, null, null, null, null, null,
                Map.of("field20", "ABC123", "iban", "GB82WEST12345698765432", "isin", "US0378331005"), "hash");

        assertThat(new RequiredFieldRuleExecutor().execute(rule(RuleCategory.MANDATORY, "field20", RuleOperator.NOT_EMPTY, null), message, null)).isEmpty();
        assertThat(new RegexRuleExecutor().execute(rule(RuleCategory.REGEX, "field20", RuleOperator.MATCHES, "[A-Z]{3}[0-9]{3}"), message, null)).isEmpty();
        assertThat(new LengthRuleExecutor().execute(rule(RuleCategory.LENGTH, "field20", RuleOperator.EXACT_LENGTH, "6"), message, null)).isEmpty();
        assertThat(new ReferenceDataRuleExecutor(new ReferenceDataService(new AuditService()))
                .execute(rule(RuleCategory.REFERENCE_DATA, "currency", RuleOperator.IN_REFERENCE_SET, "CURRENCY"), message, null)).isEmpty();
        assertThat(new ValueComparisonRuleExecutor()
                .execute(rule(RuleCategory.BUSINESS, "amount", RuleOperator.GREATER_THAN, "1"), message, null)).isEmpty();
        assertThat(new DateRuleExecutor()
                .execute(rule(RuleCategory.CROSS_FIELD, "settlementDate", RuleOperator.DATE_NOT_IN_PAST, null), message,
                        new com.swiftvalidator.validation.core.ValidationContext("c", "p", true, Map.of(), Clock.fixed(Instant.parse("2026-07-16T00:00:00Z"), ZoneOffset.UTC)))).isEmpty();
        assertThat(new FinancialIdentifierRuleExecutor()
                .execute(rule(RuleCategory.CHECKSUM, "senderBic", RuleOperator.BIC_VALID, null), message, null)).isEmpty();
        assertThat(new FinancialIdentifierRuleExecutor()
                .execute(rule(RuleCategory.CHECKSUM, "iban", RuleOperator.IBAN_VALID, null), message, null)).isEmpty();
        assertThat(new FinancialIdentifierRuleExecutor()
                .execute(rule(RuleCategory.CHECKSUM, "isin", RuleOperator.ISIN_VALID, null), message, null)).isEmpty();
    }

    private ValidationRule rule(RuleCategory category, String field, RuleOperator operator, String value) {
        return new ValidationRule("R1", "rule", MessageStandard.MT, "PAYMENT", "MT103", "SR2026", category, RuleSeverity.ERROR,
                1, null, new RuleCondition(field, operator, value, null, null), new RuleErrorDefinition("E1", "error", "fix"), true, "1");
    }
}
