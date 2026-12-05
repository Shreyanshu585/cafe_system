package com.shree.Controller;

import com.shree.DTO.ReviewDTO;
import com.shree.Service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;


    @PostMapping
    public ResponseEntity<ReviewDTO> createReview(
            @RequestBody ReviewDTO reviewDTO,
            Authentication authentication,
            @RequestHeader("Authorization") String authorizationHeader) {

        String customerEmail = authentication.getName();
        String token = authorizationHeader.substring(7);

        return new ResponseEntity<>(
                reviewService.createReview(reviewDTO, customerEmail, token),
                HttpStatus.CREATED
        );
    }


    @GetMapping
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {

        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<List<ReviewDTO>> getMyReviews(
            Authentication authentication) {

        String customerEmail = authentication.getName();

        return ResponseEntity.ok(
                reviewService.getMyReviews(customerEmail)
        );
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewDTO> getReviewById(
            @PathVariable Long reviewId) {

        return ResponseEntity.ok(
                reviewService.getReviewById(reviewId)
        );
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewDTO> updateReview(
            @PathVariable Long reviewId,
            @RequestBody ReviewDTO reviewDTO,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        return ResponseEntity.ok(
                reviewService.updateReview(
                        reviewId, reviewDTO, customerEmail
                )
        );
    }
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication) {

        String customerEmail = authentication.getName();

        reviewService.deleteReview(reviewId, customerEmail);

        return ResponseEntity.ok("Review deleted successfully");
    }

    @GetMapping("/average-rating")
    public ResponseEntity<Double> getAverageRating() {

        return ResponseEntity.ok(
                reviewService.getAverageRating()
        );
    }


}
