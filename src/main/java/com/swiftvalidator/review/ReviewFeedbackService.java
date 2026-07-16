package com.swiftvalidator.review;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ReviewFeedbackService {

    private final List<ValidationReview> reviews = new ArrayList<>();
    private final List<ModelFeedback> feedback = new ArrayList<>();

    public synchronized ModelFeedback addFeedback(String validationId, String findingId, String decision, String reviewer, String comment) {
        ModelFeedback item = new ModelFeedback(UUID.randomUUID().toString(), validationId, findingId, decision, reviewer, comment, OffsetDateTime.now());
        feedback.add(item);
        reviews.add(new ValidationReview(UUID.randomUUID().toString(), validationId, "RESOLVED", OffsetDateTime.now()));
        return item;
    }

    public synchronized List<ValidationReview> pendingReviews() {
        return reviews.stream().filter(review -> "PENDING".equals(review.status())).toList();
    }

    public synchronized ValidationReview review(String reviewId) {
        return reviews.stream().filter(review -> review.reviewId().equals(reviewId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + reviewId));
    }

    public synchronized ValidationReview decide(String reviewId, String decision) {
        ValidationReview current = review(reviewId);
        ValidationReview updated = new ValidationReview(current.reviewId(), current.validationId(), decision, OffsetDateTime.now());
        reviews.remove(current);
        reviews.add(updated);
        return updated;
    }

    public synchronized List<ModelFeedback> feedback() {
        return List.copyOf(feedback);
    }
}
