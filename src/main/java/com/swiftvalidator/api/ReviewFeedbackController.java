package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.DecisionRequest;
import com.swiftvalidator.api.dto.FeedbackRequest;
import com.swiftvalidator.api.dto.PageResponse;
import com.swiftvalidator.review.ModelFeedback;
import com.swiftvalidator.review.ReviewFeedbackService;
import com.swiftvalidator.review.ValidationReview;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ReviewFeedbackController {

    private final ReviewFeedbackService reviewFeedbackService;

    public ReviewFeedbackController(ReviewFeedbackService reviewFeedbackService) {
        this.reviewFeedbackService = reviewFeedbackService;
    }

    @PostMapping("/validations/{validationId}/feedback")
    ModelFeedback feedback(@PathVariable String validationId, @RequestBody FeedbackRequest request) {
        return reviewFeedbackService.addFeedback(validationId, request.findingId(), request.decision(), request.reviewer(), request.comment());
    }

    @GetMapping("/reviews/pending")
    PageResponse<ValidationReview> pending(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(reviewFeedbackService.pendingReviews(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "reviewId,asc" : sort, ValidationReview::reviewId);
    }

    @GetMapping("/reviews/{reviewId}")
    ValidationReview review(@PathVariable String reviewId) {
        return reviewFeedbackService.review(reviewId);
    }

    @PostMapping("/reviews/{reviewId}/decision")
    ValidationReview decision(@PathVariable String reviewId, @RequestBody DecisionRequest request) {
        return reviewFeedbackService.decide(reviewId, request.reason());
    }

    @GetMapping("/model-feedback")
    PageResponse<ModelFeedback> feedback(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size, @RequestParam(name = "sort", required = false) String sort) {
        return PaginationSupport.page(reviewFeedbackService.feedback(), page == null ? 0 : page, size == null ? 20 : size, sort == null ? "feedbackId,asc" : sort, ModelFeedback::feedbackId);
    }

    @PostMapping("/model-feedback/export")
    List<ModelFeedback> export() {
        return reviewFeedbackService.feedback();
    }
}
