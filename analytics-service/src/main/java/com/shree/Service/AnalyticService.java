package com.shree.Service;

import com.shree.DTO.*;

import java.util.List;

public interface AnalyticService {
    RevenueAnalyticsDTO getRevenueAnalytics(String token);
    OrderAnalyticsDTO getOrderAnalytics(String token);
    List<ProductAnalyticsDTO> getTopSellingProducts(String token);
    CustomerAnalyticsDTO getCustomerAnalytics(String token);
    PaymentAnalyticsDTO getPaymentAnalytics(String token);
    DashboardOverviewDTO getDashboardOverview(String token);


}
