package com.shree.Service;

import com.shree.DTO.AdminOrderPaymentDTO;
import com.shree.DTO.OrderDTO;
import com.shree.Model.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderDTO placeOder(String userEmail, String token, Long tableId);
    List<OrderDTO> getMyOrder(String userEmail);
    OrderDTO getOrderById(Long orderId , String userEmail);
    OrderDTO cancelOrder(Long orderId , String userEmail);
    OrderDTO updateOrderStatus(Long orderId , OrderStatus status);

    OrderDTO acceptOrder(Long orderId);

    OrderDTO startPreparing(Long orderId, Integer preparationMinutes);

    OrderDTO confirmPickup(Long orderId, String userEmail);

    List<OrderDTO> getAllOrders();
    OrderDTO rejectOrder(Long orderId);

    List<AdminOrderPaymentDTO> getAllOrdersWithPayments(String token);

}
