package com.shree.Service;

import com.shree.DTO.ProductDTO;

import java.util.List;

public interface ProductService {

    ProductDTO createProduct(ProductDTO productDTO);

    ProductDTO updateProduct(Long id, ProductDTO productDTO);

    ProductDTO deleteProduct(Long id);

    ProductDTO updateProductAvailability(Long id, boolean available);

    List<ProductDTO> getAllProducts();

    List<ProductDTO> getAvailableProducts();

    ProductDTO getProductById(Long id);

    List<ProductDTO> getProductsByCategory(Long categoryId);
}
