package com.swiftvalidator.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MaskingServiceTest {

    private final MaskingService maskingService = new MaskingService();

    @Test
    void masksAccountLikeValues() {
        assertThat(maskingService.maskAccountLikeValue("1234567890")).isEqualTo("****7890");
    }

    @Test
    void masksIbanBeforeModelUse() {
        assertThat(maskingService.maskRawMessageForModel(":59:/GB82WEST12345698765432"))
                .isEqualTo(":XX:[MASKED]");
    }
}
