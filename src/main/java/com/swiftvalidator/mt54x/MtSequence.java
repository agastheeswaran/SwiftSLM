package com.swiftvalidator.mt54x;

import com.swiftvalidator.mt.MtField;
import java.util.List;

public record MtSequence(
        String sequenceName,
        String qualifier,
        Integer occurrence,
        List<MtField> fields,
        List<MtSequence> childSequences
) {
}
