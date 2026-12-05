package com.shree.Service.Impl;

import com.shree.Client.ActiveTableSessionResponse;
import com.shree.Client.CartClient;
import com.shree.Client.PaymentClient;
import com.shree.Client.TableClient;
import com.shree.DTO.AdminOrderPaymentDTO;
import com.shree.DTO.OrderDTO;
import com.shree.DTO.OrderEventDTO;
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
    private final TableClient tableClient;
    private final OrderEventPublisher orderEventPublisher;

    @Override
    @Transactional
    public OrderDTO placeOder(String userEmail, String token, Long tableId) {
        // 1. Get active table session details
        ActiveTableSessionResponse session =
                tableClient.getActiveSession(tableId, token);

        Long sessionId = session.getSessionId();
        Integer tableNumber = session.getTableNumber();
        // 2. Get customer cart
        JsonNode cart = cartClient.getCart(token);

        // 3. Create order
        Order order = new Order();

        order.setUserEmail(userEmail);
        order.setStatus(OrderStatus.PENDING);
        order.setTableSessionId(sessionId);
        order.setTableNumber(tableNumber);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 4. Add cart items
        for (JsonNode cartItem : cart.get("items")) {

            OrderItem item = new OrderItem();

            item.setProductId(cartItem.get("productId").asLong());
            item.setProductName(cartItem.get("productName").asText());
            item.setPrice(cartItem.get("price").decimalValue());
            item.setQuantity(cartItem.get("quantity").asInt());

            BigDecimal subtotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            item.setSubtotal(subtotal);
            item.setOrder(order);

            order.getItems().add(item);

            totalAmount = totalAmount.add(subtotal);
        }

        // 5. Calculate total
        order.setTotalAmount(totalAmount);

        // 6. Save order
        Order savedOrder = orderRepository.save(order);

        // 7. Clear cart
        cartClient.clearCart(token);

        // 8. Publish notification event
        OrderEventDTO event = OrderEventDTO.builder()
                .orderId(savedOrder.getId())
                .customerEmail(userEmail)
                .eventType("ORDER_PLACED")
                .message("Your order has been placed successfully.")
                .createdAt(LocalDateTime.now())
                .build();

        orderEventPublisher.publishOrderEvent(event);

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
        publishOrderEvent(
                savedOrder,
                "ORDER_CANCELLED",
                "Your order has been cancelled successfully."
        );

        return OrderMapper.toDTO(orderRepository.save(order));
    }
    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        if (order.getStatus() == status) {
            return OrderMapper.toDTO(order);
        }

        order.setStatus(status);

        Order savedOrder = orderRepository.save(order);

        String eventType = null;
        String message = null;

        switch (status) {
            case CONFIRMED -> {
                eventType = "ORDER_CONFIRMED";
                message = "Your order has been accepted by the cafe.";
            }
            case PREPARING -> {
                eventType = "ORDER_PREPARING";
                message = "Your order is now being prepared.";
            }
            case READY -> {
                eventType = "ORDER_READY";
                message = "Your order is ready for collection.";
            }
            case COMPLETED -> {
                eventType = "ORDER_COMPLETED";
                message = "Your order has been completed successfully.";
            }
            case CANCELLED -> {
                eventType = "ORDER_CANCELLED";
                message = "Your order has been cancelled.";
            }
            default -> {
                // No notification for other statuses.
            }
        }

        if (eventType != null) {
            publishOrderEvent(savedOrder, eventType, message);
        }

        return OrderMapper.toDTO(savedOrder);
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
        publishOrderEvent(
                savedOrder,
                "ORDER_CONFIRMED",
                "Your order has been accepted by the cafe."
        );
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
        publishOrderEvent(
                savedOrder,
                "ORDER_PREPARING",
                "Your order is now being prepared. Estimated preparation time: "
                        + preparationMinutes + " minutes."
        );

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
        publishOrderEvent(
                savedOrder,
                "ORDER_COMPLETED",
                "Your order has been completed successfully. Thank you!"
        );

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
        publishOrderEvent(
                savedOrder,
                "ORDER_REJECTED",
                "Sorry, the cafe has rejected your order."
        );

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

    private void publishOrderEvent(
            Order order,
            String eventType,
            String message) {

        OrderEventDTO event = OrderEventDTO.builder()
                .orderId(order.getId())
                .customerEmail(order.getUserEmail())
                .eventType(eventType)
                .message(message)
                .createdAt(LocalDateTime.now())
                .build();

        orderEventPublisher.publishOrderEvent(event);
    }

}
