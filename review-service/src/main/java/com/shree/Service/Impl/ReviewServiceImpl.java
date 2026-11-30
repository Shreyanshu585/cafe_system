package com.shree.Service.Impl;

import com.shree.DTO.ReviewDTO;
import com.shree.Model.Review;
import com.shree.Repository.ReviewRepository;
import com.shree.Service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Override
    public ReviewDTO createReview(ReviewDTO reviewDTO, String customerEmail) {
        if (reviewDTO.getRating() == null ||
                reviewDTO.getRating() < 1 ||
                reviewDTO.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        if (reviewDTO.getOrderId() == null) {
            throw new RuntimeException("Order ID is required");
        }

        boolean alreadyReviewed =
                reviewRepository.existsByOrderIdAndCustomerEmail(
                        reviewDTO.getOrderId(), customerEmail);

        if (alreadyReviewed) {
            throw new RuntimeException("You have already reviewed this order");
        }

        Review review = Review.builder()
                .orderId(reviewDTO.getOrderId())
                .customerEmail(customerEmail)
                .rating(reviewDTO.getRating())
                .comment(reviewDTO.getComment())
                .build();
        Review savedReview = reviewRepository.save(review);
        return toDto(review);
    }

    @Override
    public List<ReviewDTO> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ReviewDTO> getMyReviews(String customerEmail) {
        return reviewRepository.findByCustomerEmail(customerEmail)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ReviewDTO getReviewById(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found"));
        return toDto(review);
    }

    @Override
    public ReviewDTO updateReview(Long reviewId, ReviewDTO reviewDTO, String customerEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found"));

        if (!review.getCustomerEmail().equals(customerEmail)) {
            throw new RuntimeException(
                    "You are not authorized to update this review");
        }
        if (reviewDTO.getRating() == null ||
                reviewDTO.getRating() < 1 ||
                reviewDTO.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());

        return toDto(reviewRepository.save(review));
    }

    @Override
    public void deleteReview(Long reviewId, String customerEmail) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new RuntimeException("Review not found"));

        if (!review.getCustomerEmail().equals(customerEmail)) {
            throw new RuntimeException(
                    "You are not authorized to delete this review");
        }

        reviewRepository.delete(review);


    }

    @Override
    public Double getAverageRating() {
        List<Review> reviews = reviewRepository.findAll();
        if (reviews.isEmpty()) {
            return 0.0;
        }
        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

    }

    private ReviewDTO toDto(Review review) {

        return ReviewDTO.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .customerEmail(review.getCustomerEmail())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }

}
