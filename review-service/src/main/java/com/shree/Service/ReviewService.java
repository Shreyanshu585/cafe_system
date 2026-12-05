package com.shree.Service;

import com.shree.DTO.ReviewDTO;

import java.util.List;

public interface ReviewService {

    ReviewDTO createReview(
            ReviewDTO reviewDTO,
            String customerEmail,
            String token
    );


    List<ReviewDTO> getAllReviews();


    List<ReviewDTO> getMyReviews(String customerEmail);


    ReviewDTO getReviewById(Long reviewId);


    ReviewDTO updateReview(
            Long reviewId,
            ReviewDTO reviewDTO,
            String customerEmail
    );


    void deleteReview(Long reviewId, String customerEmail);


    Double getAverageRating();



}
