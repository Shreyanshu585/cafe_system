package com.shree.Service.Impl;

import com.shree.Client.OrderClient;
import com.shree.DTO.PaymentMapper;
import com.shree.DTO.PaymentMethod;
import com.shree.DTO.PaymentStatus;
import com.shree.Model.MockPaymentResult;
import com.shree.Model.Payment;
import com.shree.Model.PaymentRequest;
import com.shree.Model.PaymentResponse;
import com.shree.Repository.PaymentRepository;
import com.shree.Service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;

    @Override
    public PaymentResponse createPayment(PaymentRequest request, String userEmail, String token) {

        JsonNode order = orderClient.getOrder(request.getOrderId(),token);

        if(order == null || order.get("totalAmount") == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found");
        }

        BigDecimal amount = order.get("totalAmount").decimalValue();

        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, " Invalid order amount");
        }

      Payment payment =paymentRepository
              .findByOrderId(request.getOrderId())
              .orElse(null);
        if(payment != null && payment.getPaymentStatus() != PaymentStatus.FAILED){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Payment already exists for this order");
        }

        PaymentStatus status;

        if(request.getPaymentMethod() == PaymentMethod.CASH){
            status = PaymentStatus.PENDING;
        }else {
            if(request.getMockPaymentResult() == null){
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select SUCCESS or FAILED for mock payment");
            }
            status = request.getMockPaymentResult() == MockPaymentResult.SUCCESS ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        }

        if (payment == null){
            payment= new Payment();
        }

        payment.setOrderId(request.getOrderId());
        payment.setUserEmail(userEmail);
        payment.setAmount(amount);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus(status);

        payment.setTransactionId(status == PaymentStatus.PENDING ? null : "MOCK-"+ UUID.randomUUID());

        payment.setPaymentDate(status == PaymentStatus.PENDING ? null : LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        return PaymentMapper.toDto(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId, String userEmail) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"
                ));

        if(!payment.getUserEmail().equals(userEmail)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Access denied");
        }

        return PaymentMapper.toDto(payment);
    }

    @Override
    public List<PaymentResponse> getMyPayments(String userEmail) {

        return paymentRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(PaymentMapper::toDto)
                .toList();
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(PaymentMapper::toDto)
                .toList();

    }


    @Override
    public PaymentResponse confirmCashPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        // Only CASH payments can be confirmed manually
        if (payment.getPaymentMethod() != PaymentMethod.CASH) {
            throw new RuntimeException(
                    "Only cash payments can be confirmed manually");
        }

        // Payment must be pending
        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new RuntimeException(
                    "Payment is not in pending status");
        }

        // Confirm cash received by owner
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());

        payment.setTransactionId(
                "CASH-" + UUID.randomUUID()
        );

        Payment savedPayment = paymentRepository.save(payment);

        return PaymentMapper.toDto(savedPayment);
    }

}
