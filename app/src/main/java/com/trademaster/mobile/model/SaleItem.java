package com.trademaster.mobile.model;

import org.json.JSONObject;

import java.math.BigDecimal;

public class SaleItem {

    private Long salesItemId;
    private Long saleId;
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal discountPercent;
    private BigDecimal discountAmount;
    private BigDecimal totalPrice;

    public static SaleItem fromJson(JSONObject jsonObject) {
        SaleItem item = new SaleItem();
        item.salesItemId = readLong(jsonObject, "salesItemId");
        item.saleId = readLong(jsonObject, "saleId");
        item.productId = readLong(jsonObject, "productId");
        item.quantity = readInteger(jsonObject, "quantity");
        item.unitPrice = readDecimal(jsonObject, "unitPrice");
        item.taxRate = readDecimal(jsonObject, "taxRate");
        item.discountPercent = readDecimal(jsonObject, "discountPercent");
        item.discountAmount = readDecimal(jsonObject, "discountAmount");
        item.totalPrice = readDecimal(jsonObject, "totalPrice");
        return item;
    }

    private static Long readLong(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return jsonObject.getLong(key);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Integer readInteger(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return jsonObject.getInt(key);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static BigDecimal readDecimal(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        try {
            return new BigDecimal(jsonObject.get(key).toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    public Long getSalesItemId() { return salesItemId; }
    public Long getSaleId() { return saleId; }
    public Long getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTaxRate() { return taxRate; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getTotalPrice() { return totalPrice; }
}
