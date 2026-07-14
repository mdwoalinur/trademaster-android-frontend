package com.trademaster.mobile.network;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.trademaster.mobile.R;
import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.Sale;
import com.trademaster.mobile.model.SaleError;
import com.trademaster.mobile.model.SaleItem;
import com.trademaster.mobile.model.Warehouse;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.ValidationUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SaleApiService {

    private final Context applicationContext;
    private final SessionManager sessionManager;

    public SaleApiService(Context context, SessionManager sessionManager) {
        this.applicationContext = context.getApplicationContext();
        this.sessionManager = sessionManager;
    }

    public void getSales(SaleListCallback callback) {
        loadSales(callback, AppConstants.REQUEST_TAG_SALE_LIST);
    }

    public void searchSales(String query, SaleListCallback callback) {
        cancelSearchRequests();
        loadSales(new SaleListCallback() {
            @Override
            public void onSuccess(List<Sale> sales) {
                callback.onSuccess(filterSales(sales, query));
            }

            @Override
            public void onError(SaleError error) {
                callback.onError(error);
            }
        }, AppConstants.REQUEST_TAG_SALE_SEARCH);
    }

    private void loadSales(SaleListCallback callback, String requestTag) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.SALES_URL,
                null,
                jsonArray -> callback.onSuccess(parseSales(jsonArray)),
                error -> callback.onError(toSaleError(error, R.string.sale_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, requestTag);
    }

    public void getSaleById(long saleId, SaleCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.SALES_URL + "/" + saleId,
                null,
                jsonObject -> callback.onSuccess(Sale.fromJson(jsonObject)),
                error -> callback.onError(toSaleError(error, R.string.sale_details_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_SALE_DETAILS);
    }

    public void getSaleItems(long saleId, SaleItemsCallback callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.SALE_ITEMS_BY_SALE_URL + "/" + saleId,
                null,
                jsonArray -> callback.onSuccess(parseSaleItems(jsonArray)),
                error -> callback.onError(toSaleError(error, R.string.sale_items_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_SALE_DETAILS);
    }

    public void getWarehouses(WarehouseListCallback callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.WAREHOUSES_URL,
                null,
                jsonArray -> callback.onSuccess(parseWarehouses(jsonArray)),
                error -> callback.onError(toSaleError(error, R.string.warehouse_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_SALE_LOOKUPS);
    }

    public void createSale(JSONObject requestBody, SaleCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.SALES_POS_CHECKOUT_URL,
                requestBody,
                jsonObject -> callback.onSuccess(Sale.fromJson(jsonObject)),
                error -> callback.onError(toSaleError(error, R.string.sale_create_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                AppConstants.DEFAULT_TIMEOUT_MS,
                0,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(applicationContext).addToRequestQueue(request, AppConstants.REQUEST_TAG_SALE_CREATE);
    }

    public void cancelListRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_LIST);
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_SEARCH);
    }

    public void cancelSearchRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_SEARCH);
    }

    public void cancelDetailsRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_DETAILS);
    }

    public void cancelCreateRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_CREATE);
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_SALE_LOOKUPS);
    }

    private void enqueue(Request<?> request, String tag) {
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                AppConstants.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(applicationContext).addToRequestQueue(request, tag);
    }

    private List<Sale> parseSales(JSONArray jsonArray) {
        List<Sale> sales = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                sales.add(Sale.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed rows instead of failing the whole list.
            }
        }
        return sales;
    }

    private List<SaleItem> parseSaleItems(JSONArray jsonArray) {
        List<SaleItem> items = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                items.add(SaleItem.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed rows instead of failing the whole list.
            }
        }
        return items;
    }

    private List<Warehouse> parseWarehouses(JSONArray jsonArray) {
        List<Warehouse> warehouses = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                warehouses.add(Warehouse.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed rows instead of failing the whole list.
            }
        }
        return warehouses;
    }

    private List<Sale> filterSales(List<Sale> sales, String query) {
        List<Sale> filtered = new ArrayList<>();
        if (ValidationUtil.isEmpty(query)) {
            filtered.addAll(sales);
            return filtered;
        }
        String normalizedQuery = query.trim().toLowerCase(Locale.getDefault());
        for (Sale sale : sales) {
            if (contains(sale.getInvoiceNo(), normalizedQuery)
                    || contains(sale.getPaymentStatus(), normalizedQuery)
                    || contains(sale.getStatus(), normalizedQuery)
                    || (sale.getCustomerId() != null && String.valueOf(sale.getCustomerId()).contains(normalizedQuery))) {
                filtered.add(sale);
            }
        }
        return filtered;
    }

    private boolean contains(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(normalizedQuery);
    }

    private SaleError toSaleError(VolleyError error, int fallbackMessageResId) {
        int statusCode = VolleyErrorHelper.getStatusCode(error);
        String message;
        if (statusCode == 401) {
            message = applicationContext.getString(R.string.session_expired);
        } else if (statusCode == 403) {
            message = applicationContext.getString(R.string.permission_denied);
        } else if (statusCode == 404) {
            message = applicationContext.getString(R.string.sale_not_found);
        } else {
            message = VolleyErrorHelper.getMessage(error);
        }
        if (message == null || message.trim().isEmpty()) {
            message = applicationContext.getString(fallbackMessageResId);
        }
        return new SaleError(statusCode, message);
    }

    public interface SaleListCallback {
        void onSuccess(List<Sale> sales);

        void onError(SaleError error);
    }

    public interface SaleCallback {
        void onSuccess(Sale sale);

        void onError(SaleError error);
    }

    public interface SaleItemsCallback {
        void onSuccess(List<SaleItem> items);

        void onError(SaleError error);
    }

    public interface WarehouseListCallback {
        void onSuccess(List<Warehouse> warehouses);

        void onError(SaleError error);
    }
}
