package com.swiftvalidator.mt54x;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class Mt54xParserTest {

    @Test
    void parsesSequencesFromMt540() throws Exception {
        String raw = Files.readString(Path.of("samples", "mt54x", "mt540-sample.txt"));

        Mt54xMessage message = new Mt54xParser().parse(raw);

        assertThat(message.messageType()).isEqualTo("MT540");
        assertThat(message.sequences()).extracting(MtSequence::sequenceName).contains("GENL", "TRADDET", "FIAC");
    }
}
