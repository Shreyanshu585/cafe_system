package com.shree.Service.Impl;

import com.shree.DTO.ProductDTO;
import com.shree.Model.Product;
import com.shree.Model.ProductMapper;
import com.shree.Repository.ProductRepository;
import com.shree.Service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        if(productRepository.existsByName((productDTO.getName()))){
            throw new RuntimeException(("Product already exists."));
        }

        Product product = Product.builder()
                .name(productDTO.getName())
                .description(productDTO.getDescription())
                .price(productDTO.getPrice())
                .imageURL(productDTO.getImageURL())
                .categoryId(productDTO.getCategoryId())
                .available(true)
                .active(true)
                .build();

        Product save = productRepository.save(product);

        return ProductMapper.toDTO(save);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));


        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setImageURL(productDTO.getImageURL());
        product.setCategoryId(productDTO.getCategoryId());

        Product updatedProduct = productRepository.save(product);
        return ProductMapper.toDTO(updatedProduct);
    }

    @Override
    public ProductDTO deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        product.setActive(false);

        return ProductMapper.toDTO(productRepository.save(product));
    }

    @Override
    public ProductDTO updateProductAvailability(Long id, boolean available) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        product.setAvailable(available);

        return ProductMapper.toDTO(productRepository.save(product));
    }

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public List<ProductDTO> getAvailableProducts() {
        return productRepository.findByActiveTrueAndAvailableTrue()
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        return ProductMapper.toDTO(product);
    }

    @Override
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        return productRepository
                .findByCategoryIdAndActiveTrueAndAvailableTrue(categoryId)
                .stream()
                .map(ProductMapper::toDTO)
                .toList();
    }
}
