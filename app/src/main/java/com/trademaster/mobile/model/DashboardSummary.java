package com.trademaster.mobile.model;

import org.json.JSONObject;

public class DashboardSummary {

    private Long totalProducts;
    private Double totalStockValue;
    private Double todaysSales;
    private Long pendingPurchaseOrders;
    private Long lowStockItems;
    private Long activeWarehouses;

    public static DashboardSummary fromJson(JSONObject jsonObject) {
        DashboardSummary summary = new DashboardSummary();
        summary.setTotalProducts(readLong(jsonObject, "totalProducts"));
        summary.setTotalStockValue(readDouble(jsonObject, "totalStockValue"));
        summary.setTodaysSales(readDouble(jsonObject, "todaysSales"));
        summary.setPendingPurchaseOrders(readLong(jsonObject, "pendingPurchaseOrders"));
        summary.setLowStockItems(readLong(jsonObject, "lowStockItems"));
        summary.setActiveWarehouses(readLong(jsonObject, "activeWarehouses"));
        return summary;
    }

    private static Long readLong(JSONObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.isNull(key) ? jsonObject.optLong(key) : null;
    }

    private static Double readDouble(JSONObject jsonObject, String key) {
        return jsonObject.has(key) && !jsonObject.isNull(key) ? jsonObject.optDouble(key) : null;
    }

    public boolean hasAnyValue() {
        return totalProducts != null
                || totalStockValue != null
                || todaysSales != null
                || pendingPurchaseOrders != null
                || lowStockItems != null
                || activeWarehouses != null;
    }

    public Long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(Long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public Double getTotalStockValue() {
        return totalStockValue;
    }

    public void setTotalStockValue(Double totalStockValue) {
        this.totalStockValue = totalStockValue;
    }

    public Double getTodaysSales() {
        return todaysSales;
    }

    public void setTodaysSales(Double todaysSales) {
        this.todaysSales = todaysSales;
    }

    public Long getPendingPurchaseOrders() {
        return pendingPurchaseOrders;
    }

    public void setPendingPurchaseOrders(Long pendingPurchaseOrders) {
        this.pendingPurchaseOrders = pendingPurchaseOrders;
    }

    public Long getLowStockItems() {
        return lowStockItems;
    }

    public void setLowStockItems(Long lowStockItems) {
        this.lowStockItems = lowStockItems;
    }

    public Long getActiveWarehouses() {
        return activeWarehouses;
    }

    public void setActiveWarehouses(Long activeWarehouses) {
        this.activeWarehouses = activeWarehouses;
    }
}
