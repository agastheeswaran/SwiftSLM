package com.swiftvalidator.scenario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.swiftvalidator.anomaly.AnomalyDetectionService;
import com.swiftvalidator.audit.AuditService;
import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.duplicate.DuplicateDetectionService;
import com.swiftvalidator.integration.KafkaEventPublisher;
import com.swiftvalidator.integration.RedisCacheFacade;
import com.swiftvalidator.linkage.SettlementLinkageService;
import com.swiftvalidator.model.ModelInferenceService;
import com.swiftvalidator.reference.ReferenceDataService;
import com.swiftvalidator.review.ReviewFeedbackService;
import com.swiftvalidator.security.MaskingService;
import com.swiftvalidator.workflow.MakerCheckerService;
import com.swiftvalidator.workflow.WorkflowStatus;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PlatformServiceScenarioTest {

    @Test
    void duplicateLinkageReferenceWorkflowModelAnomalyAuditAndCacheWork() {
        AuditService audit = new AuditService();

        DuplicateDetectionService duplicate = new DuplicateDetectionService();
        assertThat(duplicate.isDuplicate("REQ1")).isFalse();
        assertThat(duplicate.isDuplicate("REQ1")).isTrue();

        SettlementLinkageService linkage = new SettlementLinkageService();
        linkage.link("INST1", "CONF1", "CONFIRMATION");
        assertThat(linkage.findByInstruction("INST1")).hasSize(1);

        ReferenceDataService referenceData = new ReferenceDataService(audit);
        referenceData.upsert("BIC", Set.of("BANKBEBBXXX"), "maker");
        assertThat(referenceData.contains("BIC", "BANKBEBBXXX")).isTrue();

        MakerCheckerService workflow = new MakerCheckerService(audit);
        var artifact = workflow.create("RULE1", "{}", "maker");
        workflow.transition(artifact.id(), WorkflowStatus.SUBMITTED, "maker", "ready");
        assertThatThrownBy(() -> workflow.transition(artifact.id(), WorkflowStatus.APPROVED, "maker", "approve")).isInstanceOf(IllegalArgumentException.class);
        assertThat(workflow.transition(artifact.id(), WorkflowStatus.APPROVED, "checker", "ok").status()).isEqualTo(WorkflowStatus.APPROVED);

        assertThat(new ModelInferenceService(new MaskingService()).analyze("{4::16R:GENL-}", "MT543")).isNotEmpty();

        CanonicalSwiftMessage highValue = new CanonicalSwiftMessage("id", MessageStandard.MT, "PAYMENT", "MT103", "SR2026",
                null, null, null, null, null, "USD", new BigDecimal("20000000"), null, null, null, null, null, null, null, Map.of(), "hash");
        assertThat(new AnomalyDetectionService().score(highValue).anomalous()).isTrue();

        new KafkaEventPublisher(audit).publish("swift-validation-completed", "id", "VALID");
        assertThat(audit.list()).isNotEmpty();

        RedisCacheFacade cache = new RedisCacheFacade();
        cache.put("rules", "v1", Duration.ofMinutes(5));
        assertThat(cache.get("rules")).isEqualTo("v1");

        ReviewFeedbackService review = new ReviewFeedbackService();
        review.addFeedback("VAL1", "F1", "TRUE_POSITIVE", "checker", "ok");
        assertThat(review.feedback()).hasSize(1);
    }
}
