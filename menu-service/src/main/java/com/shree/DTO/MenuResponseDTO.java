package com.shree.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MenuResponseDTO {
    private Long menuItemId;
    private Long productId;
    private Long categoryId;
    private Integer displayOrder;
    private Boolean visible;

    // Product Service details
    private String productName;
    private String description;
    private BigDecimal price;
    private String imageURL;
    private Boolean available;
    private Boolean active;
}
