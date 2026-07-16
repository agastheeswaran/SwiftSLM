package com.swiftvalidator.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SwiftValidatorProperties.class)
public class SwiftValidatorAutoConfiguration {
}
