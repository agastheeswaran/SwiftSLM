package com.swiftvalidator.rules.engine;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.core.ValidationContext;
import java.util.List;

public interface ValidationRuleExecutor {

    boolean supports(ValidationRule rule);

    List<ValidationError> execute(ValidationRule rule, CanonicalSwiftMessage message, ValidationContext context);
}
