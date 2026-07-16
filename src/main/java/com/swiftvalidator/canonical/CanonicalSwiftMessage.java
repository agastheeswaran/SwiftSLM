package com.swiftvalidator.canonical;

import com.swiftvalidator.common.MessageStandard;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

public record CanonicalSwiftMessage(
        String internalMessageId,
        MessageStandard standard,
        String messageFamily,
        String messageType,
        String messageVersion,
        String senderBic,
        String receiverBic,
        String transactionReference,
        OffsetDateTime creationTime,
        LocalDate settlementDate,
        String currency,
        BigDecimal amount,
        Party debtor,
        Party creditor,
        Party debtorAgent,
        Party creditorAgent,
        RemittanceInformation remittanceInformation,
        ChargesInformation chargesInformation,
        Mt54xCanonicalMessage securitiesSettlement,
        Map<String, Object> fields,
        String rawMessageHash
) {
}
