package com.swiftvalidator.canonical;

import com.swiftvalidator.common.Mt54xBusinessFunction;
import com.swiftvalidator.common.SettlementDirection;
import com.swiftvalidator.common.SettlementMessageRole;
import com.swiftvalidator.common.SettlementPaymentType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

public record Mt54xCanonicalMessage(
        String messageReference,
        String relatedReference,
        String commonReference,
        String accountOwnerReference,
        String safekeepingAccount,
        String securitiesAccount,
        String placeOfSettlement,
        String deliveringAgent,
        String receivingAgent,
        String buyer,
        String seller,
        String tradeReference,
        String settlementTransactionType,
        String settlementCondition,
        String financialInstrumentIdentification,
        String isin,
        String instrumentDescription,
        BigDecimal quantity,
        String quantityType,
        BigDecimal settlementAmount,
        String settlementCurrency,
        BigDecimal dealPrice,
        String dealPriceCurrency,
        LocalDate tradeDate,
        LocalDate settlementDate,
        LocalTime settlementTime,
        SettlementDirection direction,
        SettlementPaymentType paymentType,
        SettlementMessageRole messageRole,
        Mt54xBusinessFunction businessFunction,
        String settlementStatus,
        String reasonCode,
        Map<String, Object> additionalFields
) {
}
