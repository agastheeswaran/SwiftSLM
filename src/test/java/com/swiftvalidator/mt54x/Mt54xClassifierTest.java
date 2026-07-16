package com.swiftvalidator.mt54x;

import static org.assertj.core.api.Assertions.assertThat;

import com.swiftvalidator.common.SettlementDirection;
import com.swiftvalidator.common.SettlementMessageRole;
import com.swiftvalidator.common.SettlementPaymentType;
import org.junit.jupiter.api.Test;

class Mt54xClassifierTest {

    @Test
    void classifiesMt543DeliverAgainstPaymentInstruction() {
        Mt54xClassification classification = Mt54xClassifier.classify("MT543");

        assertThat(classification.direction()).isEqualTo(SettlementDirection.DELIVER);
        assertThat(classification.paymentType()).isEqualTo(SettlementPaymentType.AGAINST_PAYMENT);
        assertThat(classification.messageRole()).isEqualTo(SettlementMessageRole.INSTRUCTION);
    }

    @Test
    void classifiesMt548AsStatusAdvice() {
        Mt54xClassification classification = Mt54xClassifier.classify("MT548");

        assertThat(classification.direction()).isNull();
        assertThat(classification.paymentType()).isNull();
        assertThat(classification.messageRole()).isEqualTo(SettlementMessageRole.STATUS_ADVICE);
    }
}
