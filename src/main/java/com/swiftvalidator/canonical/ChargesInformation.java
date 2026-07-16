package com.swiftvalidator.canonical;

import java.math.BigDecimal;

public record ChargesInformation(
        String chargeBearer,
        BigDecimal amount,
        String currency
) {
}
