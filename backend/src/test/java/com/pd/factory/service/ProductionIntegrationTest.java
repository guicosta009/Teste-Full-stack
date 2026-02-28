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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for production optimization: persist ingredients and products,
 * call calculateOptimalProduction(), and assert profit and suggested list.
 * Tests are transactional so the database is rolled back after each run.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductionIntegrationTest {

    @Autowired
    private ProductionService productionService;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        ingredientRepository.deleteAll();
    }

    @Test
    @DisplayName("Optimal production returns expected profit and non-empty suggestions when stock is sufficient")
    void calculateOptimalProduction_returnsExpectedProfitAndSuggestions() {
        // 3 ingredients
        Ingredient steel = ingredientRepository.save(new Ingredient("Steel", new BigDecimal("100")));
        Ingredient plastic = ingredientRepository.save(new Ingredient("Plastic", new BigDecimal("100")));
        Ingredient wood = ingredientRepository.save(new Ingredient("Wood", new BigDecimal("50")));

        // 2 products: Table (higher price) and Chair (lower price)
        // Table: 200 each, needs Steel 10 + Wood 5 per unit -> max 10 tables (Steel 100/10, Wood 50/5)
        // Chair: 80 each, needs Plastic 4 + Wood 2 per unit -> after tables, Wood=0 so 0 chairs
        // Greedy order: Table first -> 10 tables = 2000, then Chair -> 0. Total = 2000
        Product table = productRepository.save(new Product("Table", new BigDecimal("200")));
        Product chair = productRepository.save(new Product("Chair", new BigDecimal("80")));

        ProductComposition tableSteel = new ProductComposition(table, steel, new BigDecimal("10"));
        ProductComposition tableWood = new ProductComposition(table, wood, new BigDecimal("5"));
        table.getCompositions().add(tableSteel);
        table.getCompositions().add(tableWood);
        productRepository.save(table);

        ProductComposition chairPlastic = new ProductComposition(chair, plastic, new BigDecimal("4"));
        ProductComposition chairWood = new ProductComposition(chair, wood, new BigDecimal("2"));
        chair.getCompositions().add(chairPlastic);
        chair.getCompositions().add(chairWood);
        productRepository.save(chair);

        OptimalProductionResultDto result = productionService.calculateOptimalProduction();

        assertThat(result.getSuggestedProducts()).isNotEmpty();
        assertThat(result.getEstimatedTotalProfit()).isEqualByComparingTo(new BigDecimal("2000.00"));

        List<SuggestedProductionItemDto> items = result.getSuggestedProducts();
        assertThat(items).hasSize(1);
        assertThat(items.get(0).getProductName()).isEqualTo("Table");
        assertThat(items.get(0).getQuantityToProduce()).isEqualTo(10);
        assertThat(items.get(0).getSubtotalProfit()).isEqualByComparingTo(new BigDecimal("2000.00"));
    }

    @Test
    @DisplayName("Optimal production returns empty list and zero profit when stock is insufficient for any product")
    void calculateOptimalProduction_returnsEmptyWhenStockInsufficient() {
        // Minimal stock: not enough for a single unit of any product
        Ingredient steel = ingredientRepository.save(new Ingredient("Steel", new BigDecimal("0.5")));
        Ingredient plastic = ingredientRepository.save(new Ingredient("Plastic", new BigDecimal("0.5")));

        Product widget = productRepository.save(new Product("Widget", new BigDecimal("100")));
        ProductComposition comp = new ProductComposition(widget, steel, new BigDecimal("10"));
        widget.getCompositions().add(comp);
        productRepository.save(widget);

        OptimalProductionResultDto result = productionService.calculateOptimalProduction();

        assertThat(result.getSuggestedProducts()).isEmpty();
        assertThat(result.getEstimatedTotalProfit()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
