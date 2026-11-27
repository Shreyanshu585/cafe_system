package com.shree.Model;

import com.shree.DTO.CategoryDTO;

public class CategoryMapper {
    public static CategoryDTO toDTO(Category category){
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageURL(category.getImageURL())
                .active(category.isActive())
                .build();
    }
}
