package com.pd.factory.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ProductCompositionDto {

    private Long id;

    @NotNull(message = "Ingredient is required")
    private Long ingredientId;

    private String ingredientName;

    @NotNull(message = "Required quantity is required")
    private BigDecimal requiredQuantity;

    public ProductCompositionDto() {
    }

    public ProductCompositionDto(Long id, Long ingredientId, String ingredientName, BigDecimal requiredQuantity) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.requiredQuantity = requiredQuantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public BigDecimal getRequiredQuantity() {
        return requiredQuantity;
    }

    public void setRequiredQuantity(BigDecimal requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }
}
