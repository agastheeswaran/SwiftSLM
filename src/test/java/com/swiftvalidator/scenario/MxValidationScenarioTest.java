package com.swiftvalidator.scenario;

import static org.assertj.core.api.Assertions.assertThat;

import com.swiftvalidator.mx.SecureMxValidator;
import org.junit.jupiter.api.Test;

class MxValidationScenarioTest {

    @Test
    void secureMxParserRejectsDtd() {
        String xml = "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><Document>&xxe;</Document>";

        assertThat(new SecureMxValidator().validate(xml, null).valid()).isFalse();
    }

    @Test
    void secureMxParserDetectsNamespace() {
        String xml = "<?xml version=\"1.0\"?><Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\"/>";

        assertThat(new SecureMxValidator().validate(xml, null).messageIdentifier()).isEqualTo("pacs.008.001.08");
    }
}
