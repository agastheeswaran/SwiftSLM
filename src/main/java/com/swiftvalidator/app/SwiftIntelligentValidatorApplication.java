package com.swiftvalidator.app;

import com.swiftvalidator.security.MaskingService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.swiftvalidator")
public class SwiftIntelligentValidatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SwiftIntelligentValidatorApplication.class, args);
    }

    @Bean
    MaskingService maskingService() {
        return new MaskingService();
    }
}
