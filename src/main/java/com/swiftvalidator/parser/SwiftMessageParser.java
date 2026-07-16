package com.swiftvalidator.parser;

/** Parses a raw message into a standard-specific intermediate model. */
public interface SwiftMessageParser<T> {

    T parse(String rawMessage);

    boolean supports(String messageType);
}
