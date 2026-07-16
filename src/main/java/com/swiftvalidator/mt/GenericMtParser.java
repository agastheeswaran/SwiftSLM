package com.swiftvalidator.mt;

import com.swiftvalidator.parser.SwiftMessageParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GenericMtParser implements SwiftMessageParser<MtMessage> {

    private static final Pattern BLOCK_PATTERN = Pattern.compile("\\{([1-5]):(.*?)}(?=\\{|$)", Pattern.DOTALL);
    private static final Pattern FIELD_PATTERN = Pattern.compile("(?m)^:([0-9]{2,3})([A-Z]?):(.*?)(?=\\R:[0-9]{2,3}[A-Z]?:|\\R?-\\s*$)", Pattern.DOTALL);

    @Override
    public MtMessage parse(String rawMessage) {
        if (rawMessage == null || rawMessage.isBlank()) {
            throw new MtParseException("MT message is blank.");
        }
        Map<String, String> blocks = blocks(rawMessage);
        String block1 = required(blocks, "1");
        String block2 = required(blocks, "2");
        String block4 = required(blocks, "4");
        MtBlock1 basicHeader = parseBlock1(block1);
        MtBlock2 applicationHeader = parseBlock2(block2);
        List<MtField> fields = parseTextFields(block4);
        return new MtMessage(
                basicHeader,
                applicationHeader,
                parseKeyValueBlock(blocks.get("3")),
                fields,
                parseKeyValueBlock(blocks.get("5")),
                applicationHeader.messageType(),
                "SR2026",
                rawMessage
        );
    }

    @Override
    public boolean supports(String messageType) {
        return messageType != null && messageType.matches("MT[0-9]{3}");
    }

    private Map<String, String> blocks(String rawMessage) {
        Matcher matcher = BLOCK_PATTERN.matcher(rawMessage);
        Map<String, String> blocks = new LinkedHashMap<>();
        while (matcher.find()) {
            blocks.put(matcher.group(1), matcher.group(2));
        }
        if (!blocks.containsKey("4") && rawMessage.contains("{4:")) {
            int start = rawMessage.indexOf("{4:") + 3;
            int end = rawMessage.indexOf("-}", start);
            if (end > start) {
                blocks.put("4", rawMessage.substring(start, end));
            }
        }
        return blocks;
    }

    private String required(Map<String, String> blocks, String block) {
        String value = blocks.get(block);
        if (value == null || value.isBlank()) {
            throw new MtParseException("Missing required MT block " + block + ".");
        }
        return value;
    }

    private MtBlock1 parseBlock1(String value) {
        if (value.length() < 25) {
            throw new MtParseException("Invalid block 1 length.");
        }
        return new MtBlock1(value.substring(0, 1), value.substring(1, 3), value.substring(3, 15), value.substring(15, 19), value.substring(19, 25));
    }

    private MtBlock2 parseBlock2(String value) {
        if (value.length() < 4) {
            throw new MtParseException("Invalid block 2 length.");
        }
        String inputOutputId = value.substring(0, 1);
        String messageType = "MT" + value.substring(1, 4);
        String destination = value.length() >= 16 ? value.substring(4, 16) : "";
        String priority = value.length() >= 17 ? value.substring(value.length() - 1) : "";
        return new MtBlock2(inputOutputId, messageType, destination, priority);
    }

    private List<MtField> parseTextFields(String block4) {
        String normalized = block4.replace("\r\n", "\n").replace('\r', '\n').strip();
        Matcher matcher = FIELD_PATTERN.matcher(normalized);
        List<MtField> fields = new ArrayList<>();
        int sequence = 0;
        while (matcher.find()) {
            String value = matcher.group(3).strip();
            fields.add(new MtField(matcher.group(1), matcher.group(2), value, List.of(value.split("\\R")), sequence++));
        }
        if (fields.isEmpty()) {
            throw new MtParseException("No MT text fields were found in block 4.");
        }
        return List.copyOf(fields);
    }

    private Map<String, List<String>> parseKeyValueBlock(String value) {
        if (value == null || value.isBlank()) {
            return Map.of();
        }
        Map<String, List<String>> result = new LinkedHashMap<>();
        Matcher matcher = Pattern.compile("\\{([^:}]+):([^}]*)}").matcher(value);
        while (matcher.find()) {
            result.computeIfAbsent(matcher.group(1), key -> new ArrayList<>()).add(matcher.group(2));
        }
        return result;
    }
}
