
package com.shree.Client;

import lombok.Data;

@Data
public class PaymentVerificationResponse {

    private Long id;
    private Long orderId;
    private String userEmail;
    private String paymentStatus;
}
