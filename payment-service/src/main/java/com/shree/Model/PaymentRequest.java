package com.shree.Model;


import com.shree.DTO.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.jetbrains.annotations.NotNull;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentRequest {

    @NotNull
    private Long orderId;

    @NotNull
    private PaymentMethod paymentMethod;

    private MockPaymentResult mockPaymentResult;
}
