package com.neuromap.controller;

import com.neuromap.model.Review;
import com.neuromap.service.ReviewService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/places/{placeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> submit(@PathVariable Long placeId, @RequestBody ReviewRequest request, Principal principal) {
        Review review = reviewService.submitReview(placeId, principal.getName(), request.rating(), request.comment());
        return Map.of("id", review.getId(), "approved", review.isApproved());
    }

    @GetMapping("/places/{placeId}")
    public List<Map<String, Object>> approvedForPlace(@PathVariable Long placeId) {
        return reviewService.approvedReviewsForPlace(placeId).stream().map(r -> Map.<String, Object>ofEntries(
                Map.entry("id", r.getId()),
                Map.entry("username", r.getUser().getUsername()),
                Map.entry("rating", r.getRating()),
                Map.entry("comment", r.getComment()),
                Map.entry("createdAt", r.getCreatedAt().toString())
        )).toList();
    }

    @GetMapping("/pending")
    public List<Map<String, Object>> pending(Authentication authentication) {
        return reviewService.pendingReviews().stream().map(r -> Map.<String, Object>ofEntries(
                Map.entry("id", r.getId()),
                Map.entry("placeName", r.getPlace().getName()),
                Map.entry("username", r.getUser().getUsername()),
                Map.entry("rating", r.getRating()),
                Map.entry("comment", r.getComment()),
                Map.entry("createdAt", r.getCreatedAt().toString())
        )).toList();
    }

    @PatchMapping("/{id}/approve")
    public Map<String, Object> approve(@PathVariable Long id, Authentication authentication) {
        String role = authentication == null ? null : authentication.getAuthorities().toString();
        Review review = reviewService.approveReview(id, role);
        return Map.<String, Object>ofEntries(Map.entry("id", review.getId()), Map.entry("approved", review.isApproved()));
    }

    public record ReviewRequest(int rating, String comment) {}
}
