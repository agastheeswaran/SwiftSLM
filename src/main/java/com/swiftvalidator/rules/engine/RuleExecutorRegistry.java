package com.swiftvalidator.rules.engine;

import java.util.Comparator;
import java.util.List;

public class RuleExecutorRegistry {

    private final List<ValidationRuleExecutor> executors;

    public RuleExecutorRegistry(List<ValidationRuleExecutor> executors) {
        this.executors = List.copyOf(executors);
    }

    public ValidationRuleExecutor executorFor(ValidationRule rule) {
        return executors.stream()
                .filter(executor -> executor.supports(rule))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No rule executor supports " + rule.ruleCode()));
    }

    public List<ValidationRule> ordered(List<ValidationRule> rules) {
        return rules.stream()
                .sorted(Comparator.comparingInt(ValidationRule::executionOrder).thenComparing(ValidationRule::ruleCode))
                .toList();
    }
}
