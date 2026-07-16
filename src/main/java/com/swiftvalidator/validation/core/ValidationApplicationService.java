package com.swiftvalidator.validation.core;

import com.swiftvalidator.audit.AuditService;
import com.swiftvalidator.common.ErrorSource;
import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.common.RuleSeverity;
import com.swiftvalidator.common.ValidationStage;
import com.swiftvalidator.common.ValidationStatus;
import com.swiftvalidator.duplicate.DuplicateDetectionService;
import com.swiftvalidator.integration.KafkaEventPublisher;
import com.swiftvalidator.model.ModelInferenceService;
import com.swiftvalidator.mt.GenericMtParser;
import com.swiftvalidator.mt54x.Mt54xParser;
import com.swiftvalidator.mx.SecureMxValidator;
import com.swiftvalidator.validation.api.ValidationError;
import com.swiftvalidator.validation.api.ValidationRequest;
import com.swiftvalidator.validation.api.ValidationResponse;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ValidationApplicationService {

    private final DuplicateDetectionService duplicateDetectionService;
    private final ModelInferenceService modelInferenceService;
    private final SecureMxValidator secureMxValidator;
    private final AuditService auditService;
    private final KafkaEventPublisher kafkaEventPublisher;
    private final Map<String, ValidationResponse> responses = new LinkedHashMap<>();

    public ValidationApplicationService(DuplicateDetectionService duplicateDetectionService, ModelInferenceService modelInferenceService,
                                        SecureMxValidator secureMxValidator, AuditService auditService, KafkaEventPublisher kafkaEventPublisher) {
        this.duplicateDetectionService = duplicateDetectionService;
        this.modelInferenceService = modelInferenceService;
        this.secureMxValidator = secureMxValidator;
        this.auditService = auditService;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    public synchronized ValidationResponse validate(ValidationRequest request) {
        String validationId = UUID.randomUUID().toString();
        List<ValidationError> errors = new ArrayList<>();
        List<ValidationError> warnings = new ArrayList<>();
        String messageHash = Integer.toHexString(request.message().hashCode());

        if (duplicateDetectionService.isDuplicate(request.requestId() + ":" + messageHash)) {
            errors.add(error("DUPLICATE_MESSAGE", "Duplicate validation request detected.", ValidationStage.DUPLICATE, ErrorSource.DUPLICATE_DETECTOR, RuleSeverity.ERROR, false));
        }

        if (request.messageStandard() == MessageStandard.MT) {
            parseMt(request, errors);
        } else if (request.messageStandard() == MessageStandard.MX) {
            var result = secureMxValidator.validate(request.message(), null);
            if (!result.valid()) {
                errors.add(error("MX_PARSE_ERROR", "MX message could not be securely parsed.", ValidationStage.SCHEMA, ErrorSource.XSD, RuleSeverity.ERROR, false));
            }
        }

        if (request.enableSemanticValidation()) {
            modelInferenceService.analyze(request.message(), request.messageType()).forEach(finding -> warnings.add(new ValidationError(
                    finding.code(), finding.message(), null, ValidationStage.SEMANTIC, ErrorSource.SMALL_LANGUAGE_MODEL,
                    finding.reviewRequired() ? RuleSeverity.WARNING : RuleSeverity.INFO, null, null, true,
                    finding.confidence(), finding.modelVersion())));
        }

        ValidationStatus status = errors.isEmpty() ? (warnings.isEmpty() ? ValidationStatus.VALID : ValidationStatus.VALID_WITH_WARNINGS) : ValidationStatus.INVALID;
        ValidationResponse response = new ValidationResponse(validationId, request.requestId(), status, List.copyOf(errors), List.copyOf(warnings),
                Map.of("ruleSetVersion", "in-memory-0.1", "schemaVersion", "unregistered", "modelVersion", "mock-slm-0.1"), OffsetDateTime.now());
        responses.put(validationId, response);
        auditService.record("VALIDATION_COMPLETED", "VALIDATION", validationId, "system", status.name(), request.requestId());
        kafkaEventPublisher.publish("swift-validation-completed", validationId, status.name());
        return response;
    }

    public synchronized ValidationResponse get(String validationId) {
        ValidationResponse response = responses.get(validationId);
        if (response == null) {
            throw new IllegalArgumentException("Validation not found: " + validationId);
        }
        return response;
    }

    public synchronized List<ValidationResponse> list() {
        return List.copyOf(responses.values());
    }

    private void parseMt(ValidationRequest request, List<ValidationError> errors) {
        try {
            if ("MT54X".equals(request.messageFamily()) || (request.messageType() != null && request.messageType().startsWith("MT54"))) {
                new Mt54xParser().parse(request.message());
            } else {
                new GenericMtParser().parse(request.message());
            }
        } catch (RuntimeException ex) {
            errors.add(error("MT_PARSE_ERROR", ex.getMessage(), ValidationStage.PARSING, ErrorSource.PARSER, RuleSeverity.ERROR, false));
        }
    }

    private ValidationError error(String code, String message, ValidationStage stage, ErrorSource source, RuleSeverity severity, boolean ai) {
        return new ValidationError(code, message, null, stage, source, severity, null, null, ai, ai ? new BigDecimal("0.75") : null, ai ? "mock-slm-0.1" : null);
    }
}
