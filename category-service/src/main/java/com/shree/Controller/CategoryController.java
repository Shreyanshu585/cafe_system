package com.shree.Controller;

import com.shree.DTO.CategoryDTO;
import com.shree.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;


@GetMapping("/active")
    public ResponseEntity<List<CategoryDTO>> getActiveCategories() {
        return ResponseEntity.ok(categoryService.getActiveCategories());

    }

    @GetMapping
public ResponseEntity<List<CategoryDTO>> getAllCategories(){
    return ResponseEntity.ok(categoryService.getAllCategories());
}


@GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id){
    return ResponseEntity.ok(categoryService.getCategoriesById(id));
}

@PostMapping
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CategoryDTO categoryDTO){
    return ResponseEntity.ok(categoryService.createCategory(categoryDTO));
}

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDTO dto) {

        return ResponseEntity.ok(
                categoryService.updateCategory(id, dto)
        );
    }
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<CategoryDTO> deactivateCategory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.deactivateCategory(id)
        );
    }


    @PutMapping("/{id}/activate")
    public ResponseEntity<CategoryDTO> activateCategory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.activateCategory(id)
        );
    }
}
