package com.neuromap.repository;

import com.neuromap.model.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByApprovedTrueOrderByCreatedAtDesc();
    List<Review> findByApprovedFalseOrderByCreatedAtDesc();
    List<Review> findByPlaceIdAndApprovedTrueOrderByCreatedAtDesc(Long placeId);
}