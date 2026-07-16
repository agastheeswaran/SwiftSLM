package com.swiftvalidator.validation.api;

import com.swiftvalidator.common.MessageStandard;

public record ValidationRequest(
        String requestId,
        MessageStandard messageStandard,
        String messageFamily,
        String messageType,
        String messageVersion,
        String validationProfile,
        boolean enableLinkageValidation,
        boolean enableSemanticValidation,
        boolean enableAnomalyDetection,
        String message
) {
}
