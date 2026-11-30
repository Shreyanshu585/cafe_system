package com.shree.Controller;

import com.shree.DTO.OrderDTO;

import com.shree.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;



    @PostMapping("/place")
    public ResponseEntity<OrderDTO> placeOrder(
            Authentication authentication,
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam Long tableId) {

        String userEmail = authentication.getName();
        String token = authorizationHeader.substring(7);

        return ResponseEntity.ok(
                orderService.placeOder(userEmail, token, tableId)
        );
    }



    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderDTO>> getMyOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getMyOrder(authentication.getName()));

    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long orderId,
                                                 Authentication authentication) {
        return ResponseEntity.ok(orderService.getOrderById(orderId, authentication.getName()));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long orderId,
                                                Authentication authentication) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId, authentication.getName()));
    }


    @PutMapping("/{orderId}/accept")
    public ResponseEntity<OrderDTO> acceptOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.acceptOrder(orderId)
        );
    }


    @PutMapping("/{orderId}/start-preparing")
    public ResponseEntity<OrderDTO> startPreparing(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "10") Integer preparationMinutes) {

        return ResponseEntity.ok(
                orderService.startPreparing(orderId, preparationMinutes)
        );
    }

    @PutMapping("/{orderId}/confirm-pickup")
    public ResponseEntity<OrderDTO> confirmPickup(
            @PathVariable Long orderId,
            Authentication authentication) {

        return ResponseEntity.ok(
                orderService.confirmPickup(
                        orderId,
                        authentication.getName()
                )
        );
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<OrderDTO>> getAllOrders() {

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }
    @PutMapping("/{orderId}/reject")
    public ResponseEntity<OrderDTO> rejectOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                orderService.rejectOrder(orderId)
        );
    }


    @GetMapping("/admin/all-with-payments")
    public ResponseEntity<?> getAllOrdersWithPayments(
            @RequestHeader("Authorization") String authorizationHeader) {

        String token = authorizationHeader.substring(7);

        return ResponseEntity.ok(
                orderService.getAllOrdersWithPayments(token)
        );
    }

}