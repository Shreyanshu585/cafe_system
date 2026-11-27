package com.shree.Service;

import com.shree.Model.PaymentRequest;
import com.shree.Model.PaymentResponse;

import java.util.List;

public interface PaymentService {


    PaymentResponse createPayment (PaymentRequest request, String userEmail , String token);

    PaymentResponse getPaymentById(Long paymentId , String userEmail);

    List<PaymentResponse> getMyPayments(String userEmail);

    List<PaymentResponse> getAllPayments();

    PaymentResponse confirmCashPayment(Long paymentId);

}
