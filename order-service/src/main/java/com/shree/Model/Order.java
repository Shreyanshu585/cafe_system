package com.shree.Model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;

    private BigDecimal totalAmount = BigDecimal.ZERO;
    @Enumerated
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "table_session_id")
    private Long tableSessionId;
    @Column(name = "table_number")
    private Integer tableNumber;
    private LocalDateTime orderDate;

    private LocalDateTime acceptedAt;

    private LocalDateTime preparingAt;

    private LocalDateTime estimatedReadyAt;

    private LocalDateTime readyAt;

    private LocalDateTime completedAt;


    @OneToMany(mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (orderDate == null) {
            orderDate = LocalDateTime.now();
        }
    }
}
