package com.trademaster.mobile.model;

import java.util.ArrayList;
import java.util.List;

public class DashboardResponse {

    private DashboardSummary summary;
    private List<LowStockAlert> lowStockAlerts = new ArrayList<>();
    private List<RecentSale> recentSales = new ArrayList<>();
    private String lowStockError;
    private String recentSalesError;

    public DashboardSummary getSummary() {
        return summary;
    }

    public void setSummary(DashboardSummary summary) {
        this.summary = summary;
    }

    public List<LowStockAlert> getLowStockAlerts() {
        return lowStockAlerts;
    }

    public void setLowStockAlerts(List<LowStockAlert> lowStockAlerts) {
        this.lowStockAlerts = lowStockAlerts == null ? new ArrayList<>() : new ArrayList<>(lowStockAlerts);
    }

    public List<RecentSale> getRecentSales() {
        return recentSales;
    }

    public void setRecentSales(List<RecentSale> recentSales) {
        this.recentSales = recentSales == null ? new ArrayList<>() : new ArrayList<>(recentSales);
    }

    public String getLowStockError() {
        return lowStockError;
    }

    public void setLowStockError(String lowStockError) {
        this.lowStockError = lowStockError;
    }

    public String getRecentSalesError() {
        return recentSalesError;
    }

    public void setRecentSalesError(String recentSalesError) {
        this.recentSalesError = recentSalesError;
    }
}
