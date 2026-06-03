package com.neuromap.service;

import com.neuromap.model.AppUser;
import com.neuromap.model.Place;
import com.neuromap.model.Review;
import com.neuromap.repository.PlaceRepository;
import com.neuromap.repository.ReviewRepository;
import com.neuromap.repository.UserRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, PlaceRepository placeRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.placeRepository = placeRepository;
        this.userRepository = userRepository;
    }

    public Review submitReview(Long placeId, String username, int rating, String comment) {
        Place place = placeRepository.findById(placeId).orElseThrow(() -> new IllegalArgumentException("Local nao encontrado."));
        AppUser user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Utilizador nao encontrado."));
        Review review = new Review();
        review.setPlace(place);
        review.setUser(user);
        review.setRating(rating);
        review.setComment(comment);
        review.setApproved(false);
        return reviewRepository.save(review);
    }

    public Review approveReview(Long reviewId, String role) {
        if (role == null || !role.contains("ADMIN")) throw new AccessDeniedException("Acesso negado.");
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new IllegalArgumentException("Comentario nao encontrado."));
        review.setApproved(true);
        return reviewRepository.save(review);
    }

    public List<Review> pendingReviews() {
        return reviewRepository.findByApprovedFalseOrderByCreatedAtDesc();
    }

    public List<Review> approvedReviewsForPlace(Long placeId) {
        return reviewRepository.findByPlaceIdAndApprovedTrueOrderByCreatedAtDesc(placeId);
    }
}