package com.trademaster.mobile.model;

import org.json.JSONObject;

import java.math.BigDecimal;

public class Product {

    private Long id;
    private String productCode;
    private String sku;
    private String productName;
    private String description;
    private String imageUrl;
    private BigDecimal buyingPrice;
    private BigDecimal sellingPrice;
    private BigDecimal taxRate;
    private Integer minStockLevel;
    private Integer maxStockLevel;
    private Integer reorderLevel;
    private String selectUnit;
    private String status;
    private String createdAt;
    private String updatedAt;

    public static Product fromJson(JSONObject jsonObject) {
        Product product = new Product();
        product.id = readLong(jsonObject, "id");
        product.productCode = readString(jsonObject, "productCode");
        product.sku = readString(jsonObject, "sku");
        product.productName = readString(jsonObject, "productName");
        product.description = readString(jsonObject, "description");
        product.imageUrl = readString(jsonObject, "imageUrl");
        product.buyingPrice = readDecimal(jsonObject, "buyingPrice");
        product.sellingPrice = readDecimal(jsonObject, "sellingPrice");
        product.taxRate = readDecimal(jsonObject, "taxRate");
        product.minStockLevel = readInteger(jsonObject, "minStockLevel");
        product.maxStockLevel = readInteger(jsonObject, "maxStockLevel");
        product.reorderLevel = readInteger(jsonObject, "reorderLevel");
        product.selectUnit = readString(jsonObject, "selectUnit");
        product.status = readString(jsonObject, "status");
        product.createdAt = readString(jsonObject, "createdAt");
        product.updatedAt = readString(jsonObject, "updatedAt");
        return product;
    }

    private static String readString(JSONObject jsonObject, String key) {
        if (jsonObject == null || jsonObject.isNull(key)) {
            return null;
        }
        String value = jsonObject.optString(key, null);
        return value == null || value.trim().isEmpty() ? null : value;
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

    public Long getId() {
        return id;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getBuyingPrice() {
        return buyingPrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public Integer getMinStockLevel() {
        return minStockLevel;
    }

    public Integer getMaxStockLevel() {
        return maxStockLevel;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public String getSelectUnit() {
        return selectUnit;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
