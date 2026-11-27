package com.shree.Repository;

import com.shree.DTO.PaymentStatus;
import com.shree.Model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    List<Payment> findByUserEmailOrderByCreatedAtDesc(String userEmail);

    List<Payment> findAllByOrderByCreatedAtDesc();

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);
}
