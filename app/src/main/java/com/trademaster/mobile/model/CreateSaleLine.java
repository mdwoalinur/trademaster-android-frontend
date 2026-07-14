package com.trademaster.mobile.model;

import java.math.BigDecimal;

public class CreateSaleLine {

    private final Product product;
    private int quantity;

    public CreateSaleLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() {
        return product == null || product.getSellingPrice() == null ? BigDecimal.ZERO : product.getSellingPrice();
    }

    public BigDecimal getTotalPrice() {
        return getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
