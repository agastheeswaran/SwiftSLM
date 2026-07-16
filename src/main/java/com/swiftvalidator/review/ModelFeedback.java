package com.swiftvalidator.review;

import java.time.OffsetDateTime;

public record ModelFeedback(String feedbackId, String validationId, String findingId, String decision, String reviewer, String comment, OffsetDateTime createdAt) {
}
