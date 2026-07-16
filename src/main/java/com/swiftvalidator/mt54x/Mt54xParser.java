package com.swiftvalidator.mt54x;

import com.swiftvalidator.mt.GenericMtParser;
import com.swiftvalidator.mt.MtField;
import com.swiftvalidator.mt.MtMessage;
import com.swiftvalidator.parser.SwiftMessageParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Mt54xParser implements SwiftMessageParser<Mt54xMessage> {

    private final GenericMtParser delegate = new GenericMtParser();

    @Override
    public Mt54xMessage parse(String rawMessage) {
        MtMessage message = delegate.parse(rawMessage);
        if (!supports(message.messageType())) {
            throw new IllegalArgumentException("Unsupported MT54x message type: " + message.messageType());
        }
        return new Mt54xMessage(
                message.messageType(),
                message.standardsRelease(),
                message.basicHeader(),
                message.applicationHeader(),
                message.userHeaderFields(),
                parseSequences(message.textFields()),
                message.trailerFields(),
                message.rawMessage()
        );
    }

    @Override
    public boolean supports(String messageType) {
        return messageType != null && messageType.matches("MT54[0-9]");
    }

    private List<MtSequence> parseSequences(List<MtField> fields) {
        List<MtSequence> sequences = new ArrayList<>();
        String currentName = "GENL";
        int occurrence = 1;
        List<MtField> currentFields = new ArrayList<>();
        for (MtField field : fields) {
            if ("16".equals(field.tag()) && "R".equals(field.option())) {
                if (!currentFields.isEmpty()) {
                    sequences.add(new MtSequence(currentName, null, occurrence++, List.copyOf(currentFields), List.of()));
                    currentFields.clear();
                }
                currentName = field.value().strip();
            } else if ("16".equals(field.tag()) && "S".equals(field.option())) {
                sequences.add(new MtSequence(currentName, null, occurrence++, List.copyOf(currentFields), List.of()));
                currentFields.clear();
                currentName = "GENL";
            } else {
                currentFields.add(field);
            }
        }
        if (!currentFields.isEmpty()) {
            sequences.add(new MtSequence(currentName, null, occurrence, List.copyOf(currentFields), List.of()));
        }
        return List.copyOf(sequences);
    }
}
