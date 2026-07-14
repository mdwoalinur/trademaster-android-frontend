package com.trademaster.mobile.constants;

public final class AppConstants {

    public static final String PREFS_NAME = "trademaster_mobile_prefs";
    public static final String REQUEST_TAG_DEFAULT = "default_request";
    public static final String REQUEST_TAG_AUTH = "auth_request";
    public static final String REQUEST_TAG_DASHBOARD = "dashboard_request";
    public static final String REQUEST_TAG_PRODUCT_LIST = "product_list";
    public static final String REQUEST_TAG_PRODUCT_SEARCH = "product_search";
    public static final String REQUEST_TAG_PRODUCT_DETAILS = "product_details";
    public static final String REQUEST_TAG_CUSTOMER_LIST = "customer_list";
    public static final String REQUEST_TAG_CUSTOMER_SEARCH = "customer_search";
    public static final String REQUEST_TAG_CUSTOMER_DETAILS = "customer_details";
    public static final String REQUEST_TAG_SALE_LIST = "sale_list";
    public static final String REQUEST_TAG_SALE_SEARCH = "sale_search";
    public static final String REQUEST_TAG_SALE_DETAILS = "sale_details";
    public static final String REQUEST_TAG_SALE_CREATE = "sale_create";
    public static final String REQUEST_TAG_SALE_LOOKUPS = "sale_lookups";
    public static final int DEFAULT_TIMEOUT_MS = 30000;

    // Temporary routing helper for development verification. Do not write fake sessions.
    public static final boolean DEBUG_FORCE_LOGGED_OUT = false;

    private AppConstants() {
    }
}
