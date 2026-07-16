package com.swiftvalidator.model;

import java.math.BigDecimal;

public record ModelFinding(String code, String message, BigDecimal confidence, String modelVersion, boolean reviewRequired) {
}
