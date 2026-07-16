package com.swiftvalidator.mt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class GenericMtParserTest {

    private final GenericMtParser parser = new GenericMtParser();

    @Test
    void parsesValidMt103() throws Exception {
        String raw = Files.readString(Path.of("samples", "mt", "mt103-sample.txt"));

        MtMessage message = parser.parse(raw);

        assertThat(message.messageType()).isEqualTo("MT103");
        assertThat(message.textFields()).extracting(MtField::tag).contains("20", "32", "50", "59", "71");
        assertThat(message.textFields().get(0).value()).isEqualTo("TRN202607160001");
    }

    @Test
    void rejectsMissingTextBlock() {
        assertThatThrownBy(() -> parser.parse("{1:F01BANKBEBBAXXX0000000000}{2:I103FOOBARXXAXXXN}"))
                .isInstanceOf(MtParseException.class)
                .hasMessageContaining("Missing required MT block 4");
    }
}
