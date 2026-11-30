package com.shree.Repository;

import com.shree.Model.CafeTable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TableRepository extends JpaRepository<CafeTable,Long> {

    Optional<CafeTable> findByTableNumber(String tableNumber);

    boolean existsByTableNumber(String tableNumber);


}
