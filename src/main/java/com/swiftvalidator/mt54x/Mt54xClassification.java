package com.swiftvalidator.mt54x;

import com.swiftvalidator.common.Mt54xBusinessFunction;
import com.swiftvalidator.common.SettlementDirection;
import com.swiftvalidator.common.SettlementMessageRole;
import com.swiftvalidator.common.SettlementPaymentType;

public record Mt54xClassification(
        Mt54xBusinessFunction businessFunction,
        SettlementDirection direction,
        SettlementPaymentType paymentType,
        SettlementMessageRole messageRole
) {
}
