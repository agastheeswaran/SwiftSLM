package com.swiftvalidator.rules.engine;

import static org.assertj.core.api.Assertions.assertThat;

import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.RuleSeverity;
import java.util.List;
import org.junit.jupiter.api.Test;

class RuleExecutorRegistryTest {

    @Test
    void ordersRulesByExecutionOrderThenCode() {
        RuleExecutorRegistry registry = new RuleExecutorRegistry(List.of());
        ValidationRule later = rule("B", 200);
        ValidationRule first = rule("A", 100);

        assertThat(registry.ordered(List.of(later, first))).containsExactly(first, later);
    }

    private ValidationRule rule(String code, int order) {
        return new ValidationRule(
                code,
                "rule " + code,
                MessageStandard.MT,
                "PAYMENT",
                "MT103",
                "SR2026",
                RuleCategory.FORMAT,
                RuleSeverity.ERROR,
                order,
                null,
                null,
                null,
                true,
                "1"
        );
    }
}
