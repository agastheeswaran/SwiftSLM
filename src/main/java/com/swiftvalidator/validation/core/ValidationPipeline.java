package com.swiftvalidator.validation.core;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.validation.api.ValidationResponse;

public interface ValidationPipeline {

    ValidationResponse validate(CanonicalSwiftMessage message, ValidationContext context);
}
