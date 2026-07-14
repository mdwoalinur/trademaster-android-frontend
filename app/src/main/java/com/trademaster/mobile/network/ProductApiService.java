package com.trademaster.mobile.network;

import android.content.Context;
import android.net.Uri;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.trademaster.mobile.R;
import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.model.ProductError;
import com.trademaster.mobile.session.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProductApiService {

    private final Context applicationContext;
    private final SessionManager sessionManager;

    public ProductApiService(Context context, SessionManager sessionManager) {
        this.applicationContext = context.getApplicationContext();
        this.sessionManager = sessionManager;
    }

    public void getProducts(ProductListCallback callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.PRODUCTS_URL,
                null,
                jsonArray -> callback.onSuccess(parseProducts(jsonArray)),
                error -> callback.onError(toProductError(error, R.string.product_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_PRODUCT_LIST);
    }

    public void searchProducts(String query, ProductListCallback callback) {
        cancelSearchRequests();
        String url = Uri.parse(ApiConfig.PRODUCTS_SEARCH_URL)
                .buildUpon()
                .appendQueryParameter("q", query)
                .build()
                .toString();
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                jsonArray -> callback.onSuccess(parseProducts(jsonArray)),
                error -> callback.onError(toProductError(error, R.string.product_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_PRODUCT_SEARCH);
    }

    public void getProductById(long productId, ProductCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.PRODUCTS_URL + "/" + productId,
                null,
                jsonObject -> callback.onSuccess(Product.fromJson(jsonObject)),
                error -> callback.onError(toProductError(error, R.string.product_details_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_PRODUCT_DETAILS);
    }

    public void cancelListRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_PRODUCT_LIST);
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_PRODUCT_SEARCH);
    }

    public void cancelSearchRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_PRODUCT_SEARCH);
    }

    public void cancelDetailsRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_PRODUCT_DETAILS);
    }

    private List<Product> parseProducts(JSONArray jsonArray) {
        List<Product> products = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                products.add(Product.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed product rows rather than failing the whole list.
            }
        }
        return products;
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

    private ProductError toProductError(VolleyError error, int fallbackMessageResId) {
        int statusCode = VolleyErrorHelper.getStatusCode(error);
        String message;
        if (statusCode == 401) {
            message = applicationContext.getString(R.string.session_expired);
        } else if (statusCode == 403) {
            message = applicationContext.getString(R.string.permission_denied);
        } else if (statusCode == 404) {
            message = applicationContext.getString(R.string.product_not_found);
        } else {
            message = VolleyErrorHelper.getMessage(error);
        }
        if (message == null || message.trim().isEmpty()) {
            message = applicationContext.getString(fallbackMessageResId);
        }
        return new ProductError(statusCode, message);
    }

    public interface ProductListCallback {
        void onSuccess(List<Product> products);

        void onError(ProductError error);
    }

    public interface ProductCallback {
        void onSuccess(Product product);

        void onError(ProductError error);
    }
}
