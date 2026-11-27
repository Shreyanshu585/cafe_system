package com.shree.Service.Impl;

import com.shree.DTO.CategoryDTO;
import com.shree.Model.Category;
import com.shree.Model.CategoryMapper;
import com.shree.Repository.CategoryRepository;
import com.shree.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {

        if(categoryRepository.existsByName(categoryDTO.getName())){
            throw new RuntimeException("Category already exists");
        }

        Category category= Category.builder()
                .id(categoryDTO.getId())
                .name(categoryDTO.getName())
                .description(categoryDTO.getDescription())
                .imageURL(categoryDTO.getImageURL())
                .active(categoryDTO.isActive())
                .build();
        Category saved=categoryRepository.save(category);

        return CategoryMapper.toDTO(saved);
    }

    @Override
    public CategoryDTO updateCategory(Long id ,CategoryDTO categoryDTO) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));

        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setImageURL(categoryDTO.getImageURL());
        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO deactivateCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        category.setActive(false);

        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO activateCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        category.setActive(true);
        return CategoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public List<CategoryDTO> getActiveCategories() {
        return categoryRepository.findByActiveTrue()
                .stream()
                .map(CategoryMapper::toDTO)
                .toList();
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                        .stream()
                                .map(CategoryMapper::toDTO)
                                        .toList();


    }

    @Override
    public CategoryDTO getCategoriesById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));
        return CategoryMapper.toDTO(category);
    }
}
