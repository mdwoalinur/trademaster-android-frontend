package com.trademaster.mobile.model;

import org.json.JSONObject;

public class LowStockAlert {

    private String productName;
    private String warehouseName;
    private Integer currentQuantity;
    private Integer reorderLevel;

    public static LowStockAlert fromJson(JSONObject jsonObject) {
        LowStockAlert alert = new LowStockAlert();
        alert.setProductName(readString(jsonObject, "productName"));
        alert.setWarehouseName(readString(jsonObject, "warehouseName"));
        alert.setCurrentQuantity(readInteger(jsonObject, "currentQuantity"));
        alert.setReorderLevel(readInteger(jsonObject, "reorderLevel"));
        return alert;
    }

    private static String readString(JSONObject jsonObject, String key) {
        return jsonObject.isNull(key) ? "" : jsonObject.optString(key, "");
    }

    private static Integer readInteger(JSONObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.isNull(key) ? jsonObject.optInt(key) : null;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public Integer getCurrentQuantity() {
        return currentQuantity;
    }

    public void setCurrentQuantity(Integer currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }
}
