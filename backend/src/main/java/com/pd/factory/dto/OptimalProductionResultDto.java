package com.pd.factory.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OptimalProductionResultDto {

    private List<SuggestedProductionItemDto> suggestedProducts = new ArrayList<>();
    private BigDecimal estimatedTotalProfit = BigDecimal.ZERO;

    public OptimalProductionResultDto() {
    }

    public OptimalProductionResultDto(List<SuggestedProductionItemDto> suggestedProducts, BigDecimal estimatedTotalProfit) {
        this.suggestedProducts = suggestedProducts != null ? suggestedProducts : new ArrayList<>();
        this.estimatedTotalProfit = estimatedTotalProfit != null ? estimatedTotalProfit : BigDecimal.ZERO;
    }

    public List<SuggestedProductionItemDto> getSuggestedProducts() {
        return suggestedProducts;
    }

    public void setSuggestedProducts(List<SuggestedProductionItemDto> suggestedProducts) {
        this.suggestedProducts = suggestedProducts;
    }

    public BigDecimal getEstimatedTotalProfit() {
        return estimatedTotalProfit;
    }

    public void setEstimatedTotalProfit(BigDecimal estimatedTotalProfit) {
        this.estimatedTotalProfit = estimatedTotalProfit;
    }
}
