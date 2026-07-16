package com.swiftvalidator.api.dto;

public record FeedbackRequest(String findingId, String decision, String reviewer, String comment) {
}
