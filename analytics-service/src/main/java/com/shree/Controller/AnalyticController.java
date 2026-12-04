package com.shree.Controller;

import com.shree.DTO.*;
import com.shree.Service.AnalyticService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticController {

    private final AnalyticService analyticsService;

    // Complete dashboard overview
    @GetMapping("/overview")
    public ResponseEntity<DashboardOverviewDTO> getDashboardOverview(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getDashboardOverview(token)
        );
    }

    // Revenue analytics
    @GetMapping("/revenue")
    public ResponseEntity<RevenueAnalyticsDTO> getRevenueAnalytics(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getRevenueAnalytics(token)
        );
    }

    // Order analytics
    @GetMapping("/orders")
    public ResponseEntity<OrderAnalyticsDTO> getOrderAnalytics(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getOrderAnalytics(token)
        );
    }

    // Top-selling products
    @GetMapping("/top-selling-products")
    public ResponseEntity<List<ProductAnalyticsDTO>> getTopSellingProducts(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getTopSellingProducts(token)
        );
    }

    // Customer analytics
    @GetMapping("/customers")
    public ResponseEntity<CustomerAnalyticsDTO> getCustomerAnalytics(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getCustomerAnalytics(token)
        );
    }

    // Payment analytics
    @GetMapping("/payments")
    public ResponseEntity<PaymentAnalyticsDTO> getPaymentAnalytics(
            @RequestHeader("Authorization") String authHeader) {

        String token = extractToken(authHeader);

        return ResponseEntity.ok(
                analyticsService.getPaymentAnalytics(token)
        );
    }

    // Extract JWT from Authorization header
    private String extractToken(String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid Authorization header");
        }

        return authHeader.substring(7);
    }
}