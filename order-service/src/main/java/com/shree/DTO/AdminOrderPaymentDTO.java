package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminOrderPaymentDTO {
    private OrderDTO order;

    private JsonNode payment;

}
