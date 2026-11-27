package com.shree.DTO;

import com.shree.Model.CartItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class CartDTO {

    private Long id;
    private String userEmail;
    private BigDecimal totalAmount;
    private List<CartItemDTO> items;


}
