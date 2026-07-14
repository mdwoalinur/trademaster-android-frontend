package com.trademaster.mobile.network;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.trademaster.mobile.R;
import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.CustomerError;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.ValidationUtil;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CustomerApiService {

    private final Context applicationContext;
    private final SessionManager sessionManager;

    public CustomerApiService(Context context, SessionManager sessionManager) {
        this.applicationContext = context.getApplicationContext();
        this.sessionManager = sessionManager;
    }

    public void getCustomers(CustomerListCallback callback) {
        loadCustomers(callback, AppConstants.REQUEST_TAG_CUSTOMER_LIST);
    }

    private void loadCustomers(CustomerListCallback callback, String requestTag) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.CUSTOMERS_URL,
                null,
                jsonArray -> callback.onSuccess(parseCustomers(jsonArray)),
                error -> callback.onError(toCustomerError(error, R.string.customer_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, requestTag);
    }

    public void searchCustomers(String query, CustomerListCallback callback) {
        cancelSearchRequests();
        loadCustomers(new CustomerListCallback() {
            @Override
            public void onSuccess(List<Customer> customers) {
                callback.onSuccess(filterCustomers(customers, query));
            }

            @Override
            public void onError(CustomerError error) {
                callback.onError(error);
            }
        }, AppConstants.REQUEST_TAG_CUSTOMER_SEARCH);
    }

    public void getCustomerById(long customerId, CustomerCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.CUSTOMERS_URL + "/" + customerId,
                null,
                jsonObject -> callback.onSuccess(Customer.fromJson(jsonObject)),
                error -> callback.onError(toCustomerError(error, R.string.customer_details_load_failed))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request, AppConstants.REQUEST_TAG_CUSTOMER_DETAILS);
    }

    public void cancelListRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_CUSTOMER_LIST);
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_CUSTOMER_SEARCH);
    }

    public void cancelSearchRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_CUSTOMER_SEARCH);
    }

    public void cancelDetailsRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_CUSTOMER_DETAILS);
    }

    private List<Customer> parseCustomers(JSONArray jsonArray) {
        List<Customer> customers = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                customers.add(Customer.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed rows rather than failing the whole list.
            }
        }
        return customers;
    }

    private List<Customer> filterCustomers(List<Customer> customers, String query) {
        List<Customer> filtered = new ArrayList<>();
        if (ValidationUtil.isEmpty(query)) {
            filtered.addAll(customers);
            return filtered;
        }
        String normalizedQuery = query.trim().toLowerCase(Locale.getDefault());
        for (Customer customer : customers) {
            if (contains(customer.getCustomerName(), normalizedQuery)
                    || contains(customer.getCustomerCode(), normalizedQuery)) {
                filtered.add(customer);
            }
        }
        return filtered;
    }

    private boolean contains(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(normalizedQuery);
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

    private CustomerError toCustomerError(VolleyError error, int fallbackMessageResId) {
        int statusCode = VolleyErrorHelper.getStatusCode(error);
        String message;
        if (statusCode == 401) {
            message = applicationContext.getString(R.string.session_expired);
        } else if (statusCode == 403) {
            message = applicationContext.getString(R.string.permission_denied);
        } else if (statusCode == 404) {
            message = applicationContext.getString(R.string.customer_not_found);
        } else {
            message = VolleyErrorHelper.getMessage(error);
        }
        if (message == null || message.trim().isEmpty()) {
            message = applicationContext.getString(fallbackMessageResId);
        }
        return new CustomerError(statusCode, message);
    }

    public interface CustomerListCallback {
        void onSuccess(List<Customer> customers);

        void onError(CustomerError error);
    }

    public interface CustomerCallback {
        void onSuccess(Customer customer);

        void onError(CustomerError error);
    }
}
