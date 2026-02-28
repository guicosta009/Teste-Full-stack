package com.pd.factory.dto;

import java.math.BigDecimal;

public class SuggestedProductionItemDto {

    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantityToProduce;
    private BigDecimal subtotalProfit;

    public SuggestedProductionItemDto() {
    }

    public SuggestedProductionItemDto(Long productId, String productName, BigDecimal unitPrice,
                                     int quantityToProduce, BigDecimal subtotalProfit) {
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantityToProduce = quantityToProduce;
        this.subtotalProfit = subtotalProfit;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantityToProduce() {
        return quantityToProduce;
    }

    public void setQuantityToProduce(int quantityToProduce) {
        this.quantityToProduce = quantityToProduce;
    }

    public BigDecimal getSubtotalProfit() {
        return subtotalProfit;
    }

    public void setSubtotalProfit(BigDecimal subtotalProfit) {
        this.subtotalProfit = subtotalProfit;
    }
}
