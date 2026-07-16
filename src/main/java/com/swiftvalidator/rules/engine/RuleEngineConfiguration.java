package com.swiftvalidator.rules.engine;

import com.swiftvalidator.reference.ReferenceDataService;
import com.swiftvalidator.rules.engine.executor.CrossFieldRuleExecutor;
import com.swiftvalidator.rules.engine.executor.DateRuleExecutor;
import com.swiftvalidator.rules.engine.executor.FinancialIdentifierRuleExecutor;
import com.swiftvalidator.rules.engine.executor.LengthRuleExecutor;
import com.swiftvalidator.rules.engine.executor.ReferenceDataRuleExecutor;
import com.swiftvalidator.rules.engine.executor.RegexRuleExecutor;
import com.swiftvalidator.rules.engine.executor.RequiredFieldRuleExecutor;
import com.swiftvalidator.rules.engine.executor.ValueComparisonRuleExecutor;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RuleEngineConfiguration {

    @Bean
    RuleExecutorRegistry ruleExecutorRegistry(ReferenceDataService referenceDataService) {
        return new RuleExecutorRegistry(List.of(
                new RequiredFieldRuleExecutor(),
                new RegexRuleExecutor(),
                new LengthRuleExecutor(),
                new CrossFieldRuleExecutor(),
                new DateRuleExecutor(),
                new ReferenceDataRuleExecutor(referenceDataService),
                new ValueComparisonRuleExecutor(),
                new FinancialIdentifierRuleExecutor()
        ));
    }
}
