package com.swiftvalidator.anomaly;

import java.math.BigDecimal;

public record AnomalyResult(BigDecimal score, boolean anomalous, String reason) {
}
