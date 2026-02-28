package com.pd.factory.repository;

import com.pd.factory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.compositions c LEFT JOIN FETCH c.ingredient ORDER BY p.price DESC")
    List<Product> findAllWithCompositionsOrderByPriceDesc();

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.compositions c LEFT JOIN FETCH c.ingredient ORDER BY p.name")
    List<Product> findAllWithCompositions();
}
