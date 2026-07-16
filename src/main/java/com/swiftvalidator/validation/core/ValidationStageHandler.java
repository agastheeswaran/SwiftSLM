package com.swiftvalidator.validation.core;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.validation.api.ValidationError;
import java.util.List;

/** Independently testable validation stage in the deterministic-first pipeline. */
public interface ValidationStageHandler {

    ValidationStage stage();

    List<ValidationError> validate(CanonicalSwiftMessage message, ValidationContext context);
}
