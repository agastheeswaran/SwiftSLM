package com.swiftvalidator.review;

import java.time.OffsetDateTime;

public record ValidationReview(String reviewId, String validationId, String status, OffsetDateTime createdAt) {
}
