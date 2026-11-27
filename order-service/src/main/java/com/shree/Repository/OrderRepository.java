package com.shree.Repository;

import com.shree.Model.Order;
import com.shree.Model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findByUserEmail(String userEmail);

    Optional<Order> findByIdAndUserEmail(Long id , String userEmail);

    List <Order> findByUserEmailOrderByOrderDateDesc(String userEmail);

    List<Order> findByStatusAndEstimatedReadyAtLessThanEqual(
            OrderStatus status,
            LocalDateTime currentTime
    );
    List<Order> findAllByOrderByOrderDateDesc();




}
