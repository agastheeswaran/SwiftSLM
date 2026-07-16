package com.swiftvalidator.model;

import com.swiftvalidator.security.MaskingService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ModelInferenceService {

    private final MaskingService maskingService;

    public ModelInferenceService(MaskingService maskingService) {
        this.maskingService = maskingService;
    }

    public List<ModelFinding> analyze(String rawMessage, String messageType) {
        String masked = maskingService.maskRawMessageForModel(rawMessage);
        if (masked == null || masked.isBlank()) {
            return List.of();
        }
        if (messageType != null && messageType.startsWith("MT54") && !masked.contains(":20C::SEME")) {
            return List.of(new ModelFinding("SLM_MISSING_SEME", "Message may be missing settlement message reference.", new BigDecimal("0.82"), "mock-slm-0.1", true));
        }
        return List.of();
    }
}
