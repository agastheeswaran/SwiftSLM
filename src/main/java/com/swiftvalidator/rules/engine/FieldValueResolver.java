package com.swiftvalidator.rules.engine;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;

public final class FieldValueResolver {

    private FieldValueResolver() {
    }

    public static Object resolve(CanonicalSwiftMessage message, String field) {
        if (message == null || field == null) {
            return null;
        }
        return switch (field) {
            case "messageType" -> message.messageType();
            case "messageVersion" -> message.messageVersion();
            case "senderBic" -> message.senderBic();
            case "receiverBic" -> message.receiverBic();
            case "transactionReference" -> message.transactionReference();
            case "settlementDate" -> message.settlementDate();
            case "currency" -> message.currency();
            case "amount" -> message.amount();
            default -> message.fields() == null ? null : message.fields().get(field);
        };
    }
}
