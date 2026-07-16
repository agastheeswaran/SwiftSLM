package com.swiftvalidator.mt;

import java.util.List;
import java.util.Map;

public record MtMessage(
        MtBlock1 basicHeader,
        MtBlock2 applicationHeader,
        Map<String, List<String>> userHeaderFields,
        List<MtField> textFields,
        Map<String, List<String>> trailerFields,
        String messageType,
        String standardsRelease,
        String rawMessage
) {
}
