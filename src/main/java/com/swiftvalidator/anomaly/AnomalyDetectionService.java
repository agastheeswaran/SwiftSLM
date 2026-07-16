package com.swiftvalidator.anomaly;

import com.swiftvalidator.canonical.CanonicalSwiftMessage;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class AnomalyDetectionService {

    public AnomalyResult score(CanonicalSwiftMessage message) {
        if (message.amount() != null && message.amount().compareTo(new BigDecimal("10000000")) > 0) {
            return new AnomalyResult(new BigDecimal("0.95"), true, "Amount is unusually high for the default profile.");
        }
        return new AnomalyResult(new BigDecimal("0.10"), false, "No statistical anomaly detected by baseline scorer.");
    }
}
