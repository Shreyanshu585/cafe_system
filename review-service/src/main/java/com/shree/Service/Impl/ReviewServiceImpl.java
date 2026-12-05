package com.shree.Service.Impl;

import com.shree.Client.OrderClient;
import com.shree.Client.OrderVerificationResponse;
import com.shree.Client.PaymentClient;
import com.shree.Client.PaymentVerificationResponse;
import com.shree.DTO.ReviewDTO;
import com.shree.Model.Review;
import com.shree.Repository.ReviewRepository;
import com.shree.Service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.shree.Exception.BadRequestException;
import com.shree.Exception.DuplicateResourceException;
import com.shree.Exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderClient orderClient;
    private final PaymentClient paymentClient;
    @Override
    public ReviewDTO createReview(
            ReviewDTO reviewDTO,
            String customerEmail,
            String token) {

        // 1. Validate rating
        if (reviewDTO.getRating() == null
                || reviewDTO.getRating() < 1
                || reviewDTO.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        // 2. Validate order ID
        if (reviewDTO.getOrderId() == null) {
            throw new RuntimeException("Order ID is required");
        }

        Long orderId = reviewDTO.getOrderId();

        // 3. Verify order through Order Service
        OrderVerificationResponse order =
                orderClient.getOrder(orderId, token);

        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        // 4. Verify order ownership
        if (!customerEmail.equalsIgnoreCase(order.getUserEmail())) {
            throw new AccessDeniedException(
                    "You cannot review another customer's order");
        }

        // 5. Verify order is completed
        if (!"COMPLETED".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("You can review only completed orders");
        }

        // 6. Verify successful payment
        List<PaymentVerificationResponse> payments =
                paymentClient.getMyPayments(token);

        boolean paymentSuccessful = payments != null && payments.stream()
                .anyMatch(payment ->
                        orderId.equals(payment.getOrderId())
                                && customerEmail.equalsIgnoreCase(payment.getUserEmail())
                                && "SUCCESS".equalsIgnoreCase(payment.getPaymentStatus())
                );

        if (!paymentSuccessful) {
            throw new RuntimeException(
                    "A successful payment is required before reviewing this order");
        }

        // 7. Prevent duplicate reviews
        if (reviewRepository.existsByOrderIdAndCustomerEmail(
                orderId, customerEmail)) {
            throw new DuplicateResourceException(
                    "You have already reviewed this order");
        }

        // 8. Create and save review
        Review review = Review.builder()
                .orderId(orderId)
                .customerEmail(customerEmail)
                .rating(reviewDTO.getRating())
                .comment(reviewDTO.getComment())
                .build();

        Review savedReview = reviewRepository.save(review);

        return toDto(savedReview);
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
                        new ResourceNotFoundException("Review not found"));
        return toDto(review);
    }

    @Override
    public ReviewDTO updateReview(Long reviewId, ReviewDTO reviewDTO, String customerEmail) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Review not found"));

        if (!review.getCustomerEmail().equals(customerEmail)) {
            throw new AccessDeniedException(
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
                        new ResourceNotFoundException("Review not found"));

        if (!review.getCustomerEmail().equalsIgnoreCase(customerEmail)) {
            throw new AccessDeniedException(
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
