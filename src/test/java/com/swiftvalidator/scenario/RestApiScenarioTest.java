package com.swiftvalidator.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import com.swiftvalidator.api.*;
import com.swiftvalidator.audit.AuditService;
import com.swiftvalidator.duplicate.DuplicateDetectionService;
import com.swiftvalidator.integration.KafkaEventPublisher;
import com.swiftvalidator.linkage.SettlementLinkageService;
import com.swiftvalidator.model.ModelInferenceService;
import com.swiftvalidator.mx.SecureMxValidator;
import com.swiftvalidator.security.MaskingService;
import com.swiftvalidator.validation.core.ValidationApplicationService;
import org.junit.jupiter.api.Test;

class RestApiScenarioTest {

    @Test
    void controllersCanBeConstructed() {
        AuditService audit = new AuditService();
        ValidationApplicationService validation = new ValidationApplicationService(new DuplicateDetectionService(),
                new ModelInferenceService(new MaskingService()), new SecureMxValidator(), audit, new KafkaEventPublisher(audit));

        assertThat(new SwiftValidationController(validation)).isNotNull();
        assertThat(new Mt54xController(validation, new SettlementLinkageService())).isNotNull();
        assertThat(new AuditController(audit)).isNotNull();
    }
}
