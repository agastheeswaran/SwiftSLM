package com.swiftvalidator.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "swift-validator")
public record SwiftValidatorProperties(
        Validation validation,
        Message message,
        Duplicate duplicate,
        Model model,
        Cache cache,
        Mt54x mt54x,
        Security security,
        Infrastructure infrastructure
) {
    public record Validation(boolean stopOnFatal, int maximumErrors, String defaultProfile, boolean semanticValidationEnabled, boolean anomalyDetectionEnabled, boolean linkageValidationEnabled) {
    }

    public record Message(int maximumSizeBytes, boolean rawMessageRetentionEnabled) {
    }

    public record Duplicate(int redisWindowSeconds, int databaseWindowDays) {
    }

    public record Model(boolean enabled, String modelPath, String tokenizerPath, double confidenceThreshold, double reviewThreshold, long timeoutMilliseconds, boolean warmupEnabled) {
    }

    public record Cache(int rulesTtlSeconds, int referenceDataTtlSeconds, int schemasTtlSeconds, int linkageTtlSeconds) {
    }

    public record Mt54x(double amountTolerance, boolean validateSettlementCalendar, boolean validateMarketCutoff, boolean requireInstructionLinkage) {
    }

    public record Security(boolean rawMessageLoggingEnabled, boolean maskingEnabled) {
    }

    public record Infrastructure(Postgres postgres, Redis redis, Kafka kafka, Minio minio) {
    }

    public record Postgres(String url, String username, String password) {
    }

    public record Redis(String host, int port, String password) {
    }

    public record Kafka(String bootstrapServers, boolean enabled) {
    }

    public record Minio(String endpoint, String accessKey, String secretKey, String bucket) {
    }
}
