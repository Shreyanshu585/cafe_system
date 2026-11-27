package com.shree.Repository;

import com.shree.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByName(String name);

    List<Product> findByActiveTrue();

    List<Product> findByActiveTrueAndAvailableTrue();

    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);

    List<Product> findByCategoryIdAndActiveTrueAndAvailableTrue(Long categoryId);



}
