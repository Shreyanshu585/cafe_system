package com.shree.Repository;

import com.shree.Model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review ,Long> {

    List<Review> findByCustomerEmail(String customerEmail);


    Optional<Review> findByOrderId(Long orderId);


    Optional<Review> findByOrderIdAndCustomerEmail(
            Long orderId,
            String customerEmail
    );


    boolean existsByOrderIdAndCustomerEmail(
            Long orderId,
            String customerEmail
    );


    List<Review> findAllByOrderByCreatedAtDesc();



}
