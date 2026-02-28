package com.pd.factory.service;

import com.pd.factory.dto.OptimalProductionResultDto;
import com.pd.factory.dto.SuggestedProductionItemDto;
import com.pd.factory.model.Ingredient;
import com.pd.factory.model.Product;
import com.pd.factory.model.ProductComposition;
import com.pd.factory.repository.IngredientRepository;
import com.pd.factory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test to validate that the greedy algorithm chooses the highest-priced product
 * when there is a raw material conflict (limited stock shared by multiple products).
 */
@SpringBootTest
@ActiveProfiles("test")
class ProductionServiceGreedyTest {

    @Autowired
    private ProductionService productionService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        ingredientRepository.deleteAll();
    }

    @Test
    @DisplayName("When stock is limited and shared, algorithm prefers highest-price product")
    void calculateOptimalProduction_prefersHighestPriceOnIngredientConflict() {
        // Single scarce ingredient: only enough for ONE product unit total (5 units)
        Ingredient scarce = ingredientRepository.save(new Ingredient("ScarceResource", new BigDecimal("5")));

        // Product A: price 100, needs 5 units of ScarceResource (can make 1 unit)
        Product productA = productRepository.save(new Product("Product A", new BigDecimal("100")));
        ProductComposition compA = new ProductComposition(productA, scarce, new BigDecimal("5"));
        productA.getCompositions().add(compA);
        productRepository.save(productA);

        // Product B: price 50, needs 5 units of ScarceResource (would get 0 after A consumes stock)
        Product productB = productRepository.save(new Product("Product B", new BigDecimal("50")));
        ProductComposition compB = new ProductComposition(productB, scarce, new BigDecimal("5"));
        productB.getCompositions().add(compB);
        productRepository.save(productB);

        // Greedy orders by price DESC: A (100) then B (50). Should produce 1 unit of A only.
        OptimalProductionResultDto result = productionService.calculateOptimalProduction();

        assertThat(result.getSuggestedProducts()).hasSize(1);
        SuggestedProductionItemDto first = result.getSuggestedProducts().get(0);
        assertThat(first.getProductName()).isEqualTo("Product A");
        assertThat(first.getUnitPrice()).isEqualByComparingTo(new BigDecimal("100"));
        assertThat(first.getQuantityToProduce()).isEqualTo(1);
        assertThat(result.getEstimatedTotalProfit()).isEqualByComparingTo(new BigDecimal("100"));
    }
}
