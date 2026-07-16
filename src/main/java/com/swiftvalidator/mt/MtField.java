package com.swiftvalidator.mt;

import java.util.List;

public record MtField(String tag, String option, String value, List<String> lines, Integer sequence) {
}
