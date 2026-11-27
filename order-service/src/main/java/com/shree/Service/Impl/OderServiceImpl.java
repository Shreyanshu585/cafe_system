package com.shree.Service.Impl;

import com.shree.Client.CartClient;
import com.shree.Client.PaymentClient;
import com.shree.DTO.AdminOrderPaymentDTO;
import com.shree.DTO.OrderDTO;
import com.shree.DTO.OrderMapper;
import com.shree.Model.Order;
import com.shree.Model.OrderItem;
import com.shree.Model.OrderStatus;
import com.shree.Repository.OrderRepository;
import com.shree.Service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;

    @Override
    @Transactional
    public OrderDTO placeOder(String userEmail, String token) {

        JsonNode cart = cartClient.getCart(token);

        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (JsonNode cartItem : cart.get("items")) {

            OrderItem item = new OrderItem();

            item.setProductId(cartItem.get("productId").asLong());
            item.setProductName(cartItem.get("productName").asText());
            item.setPrice(cartItem.get("price").decimalValue());
            item.setQuantity(cartItem.get("quantity").asInt());

            BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            item.setSubtotal(subtotal);
            item.setOrder(order);

            order.getItems().add(item);

            totalAmount = totalAmount.add(subtotal);

        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        cartClient.clearCart(token);

        return OrderMapper.toDTO(savedOrder);

    }

    @Override
    public List<OrderDTO> getMyOrder(String userEmail) {
        return orderRepository
                .findByUserEmailOrderByOrderDateDesc(userEmail)
                .stream()
                .map(OrderMapper::toDTO)
                .toList();
    }

    @Override
    public OrderDTO getOrderById(Long orderId, String userEmail) {
        Order order = orderRepository.findByIdAndUserEmail(orderId, userEmail)
                .orElseThrow(() -> new RuntimeException("Oder not found"));

        return OrderMapper.toDTO(order);
    }

    @Override
    @Transactional
    public OrderDTO cancelOrder(Long orderId, String userEmail) {
        Order order = orderRepository
                .findByIdAndUserEmail(orderId, userEmail)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new RuntimeException(
                    "Order cannot be cancelled at this stage");
        }

        order.setStatus(OrderStatus.CANCELLED);

        Order savedOrder = orderRepository.save(order);
        return OrderMapper.toDTO(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("order not found"));

        order.setStatus(status);

        return OrderMapper.toDTO(orderRepository.save(order));
    }

    @Override
    public OrderDTO acceptOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending orders can be accepted");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        order.setAcceptedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return OrderMapper.toDTO(savedOrder);
    }

    @Override
    public OrderDTO startPreparing(Long orderId, Integer preparationMinutes) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Only confirmed orders can start preparation");
        }

        if (preparationMinutes == null || preparationMinutes <= 0) {
            throw new RuntimeException(
                    "Preparation time must be greater than zero");
        }

        LocalDateTime now = LocalDateTime.now();

        order.setStatus(OrderStatus.PREPARING);
        order.setPreparingAt(now);
        order.setEstimatedReadyAt(
                now.plusMinutes(preparationMinutes));

        Order savedOrder = orderRepository.save(order);


        return OrderMapper.toDTO(savedOrder);
    }

    @Override
    public OrderDTO confirmPickup(Long orderId, String userEmail) {
        Order order = orderRepository
                .findByIdAndUserEmail(orderId, userEmail)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            throw new RuntimeException(
                    "Order is not ready for pickup");
        }


        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return OrderMapper.toDTO(savedOrder);
    }


    @Override
    public List<OrderDTO> getAllOrders() {

        return orderRepository
                .findAllByOrderByOrderDateDesc()
                .stream()
                .map(OrderMapper::toDTO)
                .toList();
    }

    @Override
    public OrderDTO rejectOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending orders can be rejected");
        }

        order.setStatus(OrderStatus.CANCELLED);

        Order savedOrder = orderRepository.save(order);
   return OrderMapper.toDTO(savedOrder);
    }


    @Override
    public List<AdminOrderPaymentDTO> getAllOrdersWithPayments(String token) {

        // Fetch all orders
        List<OrderDTO> orders = orderRepository
                .findAllByOrderByOrderDateDesc()
                .stream()
                .map(OrderMapper::toDTO)
                .toList();

        // Fetch all payments from Payment Service
        JsonNode payments = paymentClient.getAllPayments(token);

        List<AdminOrderPaymentDTO> result = new ArrayList<>();

        // Match payments with orders using orderId
        for (OrderDTO order : orders) {

            JsonNode matchingPayment = null;

            if (payments != null && payments.isArray()) {
                for (JsonNode payment : payments) {

                    if (payment.has("orderId")
                            && payment.get("orderId").asLong() == order.getId()) {

                        matchingPayment = payment;
                        break;
                    }
                }
            }

            result.add(
                    AdminOrderPaymentDTO.builder()
                            .order(order)
                            .payment(matchingPayment)
                            .build()
            );
        }

        return result;
    }


}
