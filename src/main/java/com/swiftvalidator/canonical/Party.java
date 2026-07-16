package com.swiftvalidator.canonical;

import java.util.Map;

public record Party(
        String name,
        String accountNumber,
        String iban,
        String bic,
        String country,
        PostalAddress address,
        Map<String, String> identifiers
) {
}
