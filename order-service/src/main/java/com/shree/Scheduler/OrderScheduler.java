package com.shree.Scheduler;

import com.shree.Model.Order;
import com.shree.Model.OrderStatus;
import com.shree.Repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderScheduler {

    private final OrderRepository orderRepository;

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void updateReadyOrders(){

        LocalDateTime now = LocalDateTime.now();

        List<Order> orders= orderRepository.findByStatusAndEstimatedReadyAtLessThanEqual(
                OrderStatus.PREPARING,now
        );

        for(Order order: orders){
            order.setStatus(OrderStatus.READY);
            order.setReadyAt(now);
            log.info(
                    "Order ID {} automatically changed to READY",
                    order.getId()
            );
        }

        if (!orders.isEmpty()) {
            orderRepository.saveAll(orders);  }
    }


}
