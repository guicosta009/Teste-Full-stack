package com.pd.factory.repository;

import com.pd.factory.model.ProductComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductCompositionRepository extends JpaRepository<ProductComposition, Long> {

    boolean existsByIngredientId(Long ingredientId);
}
