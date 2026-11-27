package com.shree.Repository;

import com.shree.Model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<MenuItem, Long> {

    Optional<java.awt.MenuItem> findByProductId(Long productId);

    List<MenuItem> findByVisibleTrueOrderByDisplayOrderAsc();

    List<MenuItem> findByCategoryIdAndVisibleTrueOrderByDisplayOrderAsc(
            Long categoryId
    );

    List<MenuItem> findByCategoryIdOrderByDisplayOrderAsc(
            Long categoryId
    );
    List<MenuItem> findAllByOrderByCreatedAtDesc();
    boolean existsByProductId(Long productId);
    long countByVisibleTrue();

    long countByVisibleFalse();




}
