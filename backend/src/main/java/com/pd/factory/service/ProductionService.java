package com.pd.factory.service;

import com.pd.factory.dto.OptimalProductionResultDto;
import com.pd.factory.dto.SuggestedProductionItemDto;
import com.pd.factory.model.Ingredient;
import com.pd.factory.model.Product;
import com.pd.factory.model.ProductComposition;
import com.pd.factory.repository.IngredientRepository;
import com.pd.factory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Serviço de otimização de produção.
 * Utiliza Algoritmo Guloso (Greedy): maximização de lucro com restrição de estoque.
 * Produtos ordenados por preço de venda decrescente; para cada um calcula-se a quantidade
 * máxima fabricável com o estoque (simulado) atual e adiciona à sugestão, deduzindo do estoque temporário.
 */
@Service
public class ProductionService {

    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;

    public ProductionService(ProductRepository productRepository, IngredientRepository ingredientRepository) {
        this.productRepository = productRepository;
        this.ingredientRepository = ingredientRepository;
    }

    /**
     * Algoritmo Guloso (Greedy): resolve o problema de maximização de lucro sob restrição de estoque
     * priorizando produtos de maior preço e, para cada um, alocando o máximo possível de unidades
     * dado o estoque temporário; após cada alocação o estoque é atualizado (simulação, sem alterar o banco).
     */
    @Transactional(readOnly = true)
    public OptimalProductionResultDto calculateOptimalProduction() {
        List<Product> productsOrderedByPrice = productRepository.findAllWithCompositionsOrderByPriceDesc();
        if (productsOrderedByPrice.isEmpty()) {
            return new OptimalProductionResultDto(Collections.emptyList(), BigDecimal.ZERO);
        }

        Map<Long, BigDecimal> temporaryStockByIngredientId = buildTemporaryStockMap();

        List<SuggestedProductionItemDto> suggestedItems = new ArrayList<>();

        for (Product product : productsOrderedByPrice) {
            if (product.getCompositions() == null || product.getCompositions().isEmpty()) {
                continue;
            }

            int maxQuantityProducible = computeMaxQuantityProducible(product, temporaryStockByIngredientId);
            if (maxQuantityProducible <= 0) {
                continue;
            }

            deductFromTemporaryStock(product, maxQuantityProducible, temporaryStockByIngredientId);

            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotalProfit = unitPrice.multiply(BigDecimal.valueOf(maxQuantityProducible))
                    .setScale(2, RoundingMode.HALF_UP);

            suggestedItems.add(new SuggestedProductionItemDto(
                    product.getId(),
                    product.getName(),
                    unitPrice,
                    maxQuantityProducible,
                    subtotalProfit
            ));
        }

        BigDecimal estimatedTotalProfit = suggestedItems.stream()
                .map(SuggestedProductionItemDto::getSubtotalProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OptimalProductionResultDto(suggestedItems, estimatedTotalProfit);
    }

    private Map<Long, BigDecimal> buildTemporaryStockMap() {
        return ingredientRepository.findAll().stream()
                .collect(Collectors.toMap(Ingredient::getId, i -> i.getStockQuantity().setScale(4, RoundingMode.HALF_UP)));
    }

    private int computeMaxQuantityProducible(Product product, Map<Long, BigDecimal> temporaryStock) {
        int maxQuantity = Integer.MAX_VALUE;

        for (ProductComposition comp : product.getCompositions()) {
            Long ingredientId = comp.getIngredient().getId();
            BigDecimal available = temporaryStock.getOrDefault(ingredientId, BigDecimal.ZERO);
            BigDecimal requiredPerUnit = comp.getRequiredQuantity();

            if (requiredPerUnit.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            int possibleForThisIngredient = available.divide(requiredPerUnit, 0, RoundingMode.DOWN).intValue();
            maxQuantity = Math.min(maxQuantity, possibleForThisIngredient);
        }

        return maxQuantity == Integer.MAX_VALUE ? 0 : maxQuantity;
    }

    private void deductFromTemporaryStock(Product product, int quantity, Map<Long, BigDecimal> temporaryStock) {
        for (ProductComposition comp : product.getCompositions()) {
            Long ingredientId = comp.getIngredient().getId();
            BigDecimal toDeduct = comp.getRequiredQuantity().multiply(BigDecimal.valueOf(quantity));
            temporaryStock.computeIfPresent(ingredientId, (k, current) -> current.subtract(toDeduct).max(BigDecimal.ZERO));
        }
    }
}
