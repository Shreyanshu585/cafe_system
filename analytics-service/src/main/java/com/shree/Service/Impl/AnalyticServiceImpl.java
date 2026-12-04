package com.shree.Service.Impl;

import com.shree.Client.OrderClient;
import com.shree.Client.PaymentClient;
import com.shree.DTO.*;
import com.shree.Service.AnalyticService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static java.util.stream.Collectors.toSet;


@Service
@RequiredArgsConstructor
public class AnalyticServiceImpl implements AnalyticService {

    private final OrderClient orderClient;
    private final PaymentClient paymentClient;

    @Override
    public RevenueAnalyticsDTO getRevenueAnalytics(String token) {

        List<PaymentDTO> payments = paymentClient.getAllPayments(token);
        LocalDate today = LocalDate.now();
        LocalDateTime startOfToday = today.atStartOfDay();
        LocalDateTime startOfWeek = today
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay();

        LocalDateTime startOfMonth = today
                .withDayOfMonth(1)
                .atStartOfDay();

        BigDecimal todayRevenue = BigDecimal.ZERO;
        BigDecimal weeklyRevenue = BigDecimal.ZERO;
        BigDecimal monthlyRevenue = BigDecimal.ZERO;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal cashRevenue = BigDecimal.ZERO;
        BigDecimal onlineRevenue = BigDecimal.ZERO;
        BigDecimal refundedAmount = BigDecimal.ZERO;

        for (PaymentDTO payment : payments) {

            BigDecimal amount = payment.getAmount() != null
                    ? payment.getAmount()
                    : BigDecimal.ZERO;

            String status = payment.getPaymentStatus();
            String method = payment.getPaymentMethod();

            if ("REFUNDED".equals(status)) {
                refundedAmount = refundedAmount.add(amount);
                continue;
            }

            if (!"SUCCESS".equals(status)) {
                continue;
            }

            totalRevenue = totalRevenue.add(amount);

            if ("CASH".equals(method)) {
                cashRevenue = cashRevenue.add(amount);
            } else if ("UPI".equals(method) || "CARD".equals(method)) {
                onlineRevenue = onlineRevenue.add(amount);
            }

            LocalDateTime paymentDate = payment.getPaymentDate() != null
                    ? payment.getPaymentDate()
                    : payment.getCreatedAt();

            if (paymentDate != null) {

                if (!paymentDate.isBefore(startOfToday)) {
                    todayRevenue = todayRevenue.add(amount);
                }

                if (!paymentDate.isBefore(startOfWeek)) {
                    weeklyRevenue = weeklyRevenue.add(amount);
                }

                if (!paymentDate.isBefore(startOfMonth)) {
                    monthlyRevenue = monthlyRevenue.add(amount);
                }
            }
        }

        return RevenueAnalyticsDTO.builder()
                .todayRevenue(todayRevenue)
                .weeklyRevenue(weeklyRevenue)
                .monthlyRevenue(monthlyRevenue)
                .totalRevenue(totalRevenue)
                .cashRevenue(cashRevenue)
                .onlineRevenue(onlineRevenue)
                .refundedAmount(refundedAmount)
                .build();
    }





    @Override
    public OrderAnalyticsDTO getOrderAnalytics(String token) {

        List<OrderDTO> orders = orderClient.getAllOrders(token);

        long totalOrders = 0;
        long pendingOrders = 0;
        long confirmedOrders = 0;
        long preparingOrders = 0;
        long readyOrders = 0;
        long completedOrders = 0;
        long cancelledOrders = 0;

        for (OrderDTO order : orders) {

            totalOrders++;

            String status = String.valueOf(order.getStatus());

            if (status == null) {
                continue;
            }

            switch (status.toUpperCase()) {

                case "PENDING":
                    pendingOrders++;
                    break;

                case "CONFIRMED":
                    confirmedOrders++;
                    break;

                case "PREPARING":
                    preparingOrders++;
                    break;

                case "READY":
                    readyOrders++;
                    break;

                case "COMPLETED":
                    completedOrders++;
                    break;

                case "CANCELLED":
                    cancelledOrders++;
                    break;
            }
        }

        return OrderAnalyticsDTO.builder()
                .totalOrders(totalOrders)
                .pendingOrders(pendingOrders)
                .confirmedOrders(confirmedOrders)
                .preparingOrders(preparingOrders)
                .readyOrders(readyOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .rejectedOrders(0L)
                .build();
    }

    @Override
    public List<ProductAnalyticsDTO> getTopSellingProducts(String token) {

        List<OrderDTO> orders = orderClient.getAllOrders(token);
        List<PaymentDTO> payments = paymentClient.getAllPayments(token);
        List<ProductAnalyticsDTO> result = new ArrayList<>();

        Set<Long> paidOrderIds = payments.stream()
                .filter(payment -> "SUCCESS".equals(payment.getPaymentStatus()))
                .map(PaymentDTO::getOrderId)
                .collect(toSet());

        Map<Long , ProductAnalyticsDTO> productMap =new HashMap<>();

        for(OrderDTO order : orders){

            if(!"COMPLETED".equalsIgnoreCase(String.valueOf(order.getStatus())) || !paidOrderIds.contains(order.getId())){
                continue;
            }

            if(order.getItems() == null){
                continue;
            }
            for(var item : order.getItems()) {
                Long productId = item.getProductId();

                ProductAnalyticsDTO product = productMap.get(productId);

                if(product == null){
                    product = ProductAnalyticsDTO.builder()
                            .productId(productId)
                            .productName(item.getProductName())
                            .totalQuantitySold(0)
                            .totalRevenue(BigDecimal.ZERO)
                            .build();
                    productMap.put(productId, product);
                }

 product.setTotalQuantitySold(
                        product.getTotalQuantitySold() + item.getQuantity());
                product.setTotalRevenue(
                        product.getTotalRevenue().add(item.getSubtotal()));
            }
            result.addAll(productMap.values());
        }

        result.sort((a, b) ->
                b.getTotalQuantitySold().compareTo(a.getTotalQuantitySold())
        );

        return result.stream()
                .limit(10)
                .toList();
    }

    @Override
    public CustomerAnalyticsDTO getCustomerAnalytics(String token) {

        List<OrderDTO> orders = orderClient.getAllOrders(token);

        Set<String> allCustomers = new HashSet<>();
        Set<String> activeCustomers = new HashSet<>();

        Map<String, Integer> customerOrderCount =
                new HashMap<>();

        LocalDate today = LocalDate.now();

        for (OrderDTO order : orders) {

            String email = order.getUserEmail();

            if (email == null || email.isBlank()) {
                continue;
            }

            // Customers who have placed at least one order
            allCustomers.add(email);

            // Count orders for each customer
            customerOrderCount.merge(email, 1, Integer::sum);

            // Active customers: customers who ordered today
            if (order.getOrderDate() != null
                    && order.getOrderDate().toLocalDate().equals(today)) {

                activeCustomers.add(email);
            }
        }

        // Customers who have placed more than one order
        long repeatCustomers = customerOrderCount.values()
                .stream()
                .filter(count -> count > 1)
                .count();

        return CustomerAnalyticsDTO.builder()
                .totalCustomers((long) allCustomers.size())
                .activeCustomers((long) activeCustomers.size())
                .repeatCustomers(repeatCustomers)
                .newCustomersToday(0L)
                .build();
    }

    @Override
    public PaymentAnalyticsDTO getPaymentAnalytics(String token) {
        List<PaymentDTO> payments = paymentClient.getAllPayments(token);

        long totalPayments = 0;
        long successfulPayments = 0;
        long pendingPayments = 0;
        long failedPayments = 0;
        long refundedPayments = 0;

        BigDecimal cashPayments = BigDecimal.ZERO;
        BigDecimal upiPayments = BigDecimal.ZERO;
        BigDecimal cardPayments = BigDecimal.ZERO;
        BigDecimal totalCollectedAmount = BigDecimal.ZERO;

        for (PaymentDTO payment : payments) {

            totalPayments++;

            String status = payment.getPaymentStatus();
            String method = payment.getPaymentMethod();

            BigDecimal amount = payment.getAmount() != null
                    ? payment.getAmount()
                    : BigDecimal.ZERO;

            if (status == null) {
                continue;
            }

            switch (status.toUpperCase()) {

                case "SUCCESS":
                    successfulPayments++;
                    totalCollectedAmount = totalCollectedAmount.add(amount);

                    if ("CASH".equalsIgnoreCase(method)) {
                        cashPayments = cashPayments.add(amount);
                    } else if ("UPI".equalsIgnoreCase(method)) {
                        upiPayments = upiPayments.add(amount);
                    } else if ("CARD".equalsIgnoreCase(method)) {
                        cardPayments = cardPayments.add(amount);
                    }
                    break;

                case "PENDING":
                    pendingPayments++;
                    break;

                case "FAILED":
                    failedPayments++;
                    break;

                case "REFUNDED":
                    refundedPayments++;
                    break;
            }
        }

        return PaymentAnalyticsDTO.builder()
                .totalPayments(totalPayments)
                .successfulPayments(successfulPayments)
                .pendingPayments(pendingPayments)
                .failedPayments(failedPayments)
                .refundedPayments(refundedPayments)
                .cashPayments(cashPayments)
                .upiPayments(upiPayments)
                .cardPayments(cardPayments)
                .totalCollectedAmount(totalCollectedAmount)
                .build();
    }

    @Override
    public DashboardOverviewDTO getDashboardOverview(String token) {
        RevenueAnalyticsDTO revenue =
                getRevenueAnalytics(token);

        OrderAnalyticsDTO orders =
                getOrderAnalytics(token);

        CustomerAnalyticsDTO customers =
                getCustomerAnalytics(token);

        PaymentAnalyticsDTO payments =
                getPaymentAnalytics(token);

        return DashboardOverviewDTO.builder()
                .revenue(revenue)
                .orders(orders)
                .customers(customers)
                .payments(payments)
                .build();
    }
}
