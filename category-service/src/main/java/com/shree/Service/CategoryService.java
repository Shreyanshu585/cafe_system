package com.shree.Service;

import com.shree.DTO.CategoryDTO;

import java.util.List;

public interface CategoryService {
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    CategoryDTO deactivateCategory(Long id);
    CategoryDTO activateCategory(Long id);
    List<CategoryDTO> getActiveCategories();
    List<CategoryDTO> getAllCategories();
    CategoryDTO getCategoriesById(Long Id);

}
