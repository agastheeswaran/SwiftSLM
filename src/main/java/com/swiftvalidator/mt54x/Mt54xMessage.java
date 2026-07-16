package com.swiftvalidator.mt54x;

import com.swiftvalidator.mt.MtBlock1;
import com.swiftvalidator.mt.MtBlock2;
import java.util.List;
import java.util.Map;

public record Mt54xMessage(
        String messageType,
        String standardsRelease,
        MtBlock1 basicHeader,
        MtBlock2 applicationHeader,
        Map<String, List<String>> userHeaderFields,
        List<MtSequence> sequences,
        Map<String, List<String>> trailerFields,
        String rawMessage
) {
}
