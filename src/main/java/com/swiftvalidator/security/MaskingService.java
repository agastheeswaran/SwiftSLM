package com.swiftvalidator.security;

public class MaskingService {

    public String maskAccountLikeValue(String value) {
        if (value == null || value.length() <= 4) {
            return "****";
        }
        return "****" + value.substring(value.length() - 4);
    }

    public String maskRawMessageForModel(String rawMessage) {
        if (rawMessage == null) {
            return null;
        }
        return rawMessage
                .replaceAll("(?i)[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}", "[IBAN_MASKED]")
                .replaceAll("(?m)^:5[09][A-Z]?:.*(?:\\R(?!:).*)*", ":XX:[MASKED]");
    }
}
