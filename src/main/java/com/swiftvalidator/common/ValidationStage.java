package com.swiftvalidator.common;

public enum ValidationStage {
    TRANSPORT,
    PARSING,
    SCHEMA,
    STRUCTURE,
    MANDATORY,
    FORMAT,
    LENGTH,
    CODE_LIST,
    CHECKSUM,
    CROSS_FIELD,
    CONDITIONAL,
    BUSINESS,
    REFERENCE_DATA,
    DUPLICATE,
    LINKAGE,
    SEMANTIC,
    ANOMALY
}
