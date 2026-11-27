package com.shree.Controller;

import com.shree.Model.PaymentRequest;
import com.shree.Model.PaymentResponse;
import com.shree.Service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request,
                                                         Authentication authentication,
                                                         @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        String userEmail = authentication.getName();
        String token = authHeader.substring(7);

        PaymentResponse response = paymentService.createPayment(request, userEmail, token);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(
                        paymentId, authentication.getName()
                )
        );
    }

    @GetMapping("/my-payments")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(Authentication authentication) {
        return ResponseEntity.ok(paymentService.getMyPayments(authentication.getName()));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(paymentService.getAllPayments());
    }


    @PutMapping("/admin/confirm-cash/{paymentId}")
    public ResponseEntity<PaymentResponse> confirmCashPayment(
            @PathVariable Long paymentId) {

        PaymentResponse response =
                paymentService.confirmCashPayment(paymentId);

        return ResponseEntity.ok(response);
    }


}
