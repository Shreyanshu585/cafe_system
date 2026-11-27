package com.shree.Model;

import com.shree.DTO.ProductDTO;

public class ProductMapper {
    public static ProductDTO toDTO(Product product) {

        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .imageURL(product.getImageURL())
                .categoryId(product.getCategoryId())
                .available(product.isAvailable())
                .active(product.isActive())
                .build();
    }


}
