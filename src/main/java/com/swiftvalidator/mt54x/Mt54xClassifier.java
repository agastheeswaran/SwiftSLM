package com.swiftvalidator.mt54x;

import com.swiftvalidator.common.Mt54xBusinessFunction;
import com.swiftvalidator.common.SettlementDirection;
import com.swiftvalidator.common.SettlementMessageRole;
import com.swiftvalidator.common.SettlementPaymentType;
import java.util.Map;

public final class Mt54xClassifier {

    private static final Map<String, Mt54xClassification> CLASSIFICATIONS = Map.of(
            "MT540", new Mt54xClassification(Mt54xBusinessFunction.RECEIVE_FREE, SettlementDirection.RECEIVE, SettlementPaymentType.FREE_OF_PAYMENT, SettlementMessageRole.INSTRUCTION),
            "MT541", new Mt54xClassification(Mt54xBusinessFunction.RECEIVE_AGAINST_PAYMENT, SettlementDirection.RECEIVE, SettlementPaymentType.AGAINST_PAYMENT, SettlementMessageRole.INSTRUCTION),
            "MT542", new Mt54xClassification(Mt54xBusinessFunction.DELIVER_FREE, SettlementDirection.DELIVER, SettlementPaymentType.FREE_OF_PAYMENT, SettlementMessageRole.INSTRUCTION),
            "MT543", new Mt54xClassification(Mt54xBusinessFunction.DELIVER_AGAINST_PAYMENT, SettlementDirection.DELIVER, SettlementPaymentType.AGAINST_PAYMENT, SettlementMessageRole.INSTRUCTION),
            "MT544", new Mt54xClassification(Mt54xBusinessFunction.RECEIVE_FREE_CONFIRMATION, SettlementDirection.RECEIVE, SettlementPaymentType.FREE_OF_PAYMENT, SettlementMessageRole.CONFIRMATION),
            "MT545", new Mt54xClassification(Mt54xBusinessFunction.RECEIVE_AGAINST_PAYMENT_CONFIRMATION, SettlementDirection.RECEIVE, SettlementPaymentType.AGAINST_PAYMENT, SettlementMessageRole.CONFIRMATION),
            "MT546", new Mt54xClassification(Mt54xBusinessFunction.DELIVER_FREE_CONFIRMATION, SettlementDirection.DELIVER, SettlementPaymentType.FREE_OF_PAYMENT, SettlementMessageRole.CONFIRMATION),
            "MT547", new Mt54xClassification(Mt54xBusinessFunction.DELIVER_AGAINST_PAYMENT_CONFIRMATION, SettlementDirection.DELIVER, SettlementPaymentType.AGAINST_PAYMENT, SettlementMessageRole.CONFIRMATION),
            "MT548", new Mt54xClassification(Mt54xBusinessFunction.SETTLEMENT_STATUS_ADVICE, null, null, SettlementMessageRole.STATUS_ADVICE),
            "MT549", new Mt54xClassification(Mt54xBusinessFunction.STATUS_REQUEST, null, null, SettlementMessageRole.STATUS_REQUEST)
    );

    private Mt54xClassifier() {
    }

    public static Mt54xClassification classify(String messageType) {
        Mt54xClassification classification = CLASSIFICATIONS.get(messageType);
        if (classification == null) {
            throw new IllegalArgumentException("Unsupported MT54x message type: " + messageType);
        }
        return classification;
    }
}
