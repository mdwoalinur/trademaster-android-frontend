package com.trademaster.mobile.network;

public final class ApiConfig {

    public static final String EMULATOR_BASE_URL = "http://10.0.2.2:8080/api/";
    public static final String REAL_DEVICE_EXAMPLE_BASE_URL = "http://192.168.0.100:8080/api/";
    public static final String BASE_URL = EMULATOR_BASE_URL;
    public static final String AUTH_LOGIN_URL = BASE_URL + "auth/login";
    public static final String AUTH_ME_URL = BASE_URL + "auth/me";
    public static final String DASHBOARD_SUMMARY_URL = BASE_URL + "dashboard/summary";
    public static final String DASHBOARD_LOW_STOCK_ALERTS_URL = BASE_URL + "dashboard/low-stock-alerts";
    public static final String DASHBOARD_RECENT_SALES_URL = BASE_URL + "dashboard/recent-sales?limit=5";
    public static final String PRODUCTS_URL = BASE_URL + "products";
    public static final String PRODUCTS_SEARCH_URL = BASE_URL + "products/search";
    public static final String CUSTOMERS_URL = BASE_URL + "customers";
    public static final String SALES_URL = BASE_URL + "sales";
    public static final String SALES_POS_CHECKOUT_URL = BASE_URL + "sales/pos-checkout";
    public static final String SALE_ITEMS_BY_SALE_URL = BASE_URL + "sale-items/by-sale";
    public static final String WAREHOUSES_URL = BASE_URL + "warehouses";
    public static final String STATIC_BASE_URL = EMULATOR_BASE_URL.substring(0, EMULATOR_BASE_URL.length() - 4);

    private ApiConfig() {
    }
}
