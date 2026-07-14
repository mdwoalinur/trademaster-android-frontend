package com.trademaster.mobile.network;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.trademaster.mobile.R;
import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.DashboardError;
import com.trademaster.mobile.model.DashboardResponse;
import com.trademaster.mobile.model.DashboardSummary;
import com.trademaster.mobile.model.LowStockAlert;
import com.trademaster.mobile.model.RecentSale;
import com.trademaster.mobile.session.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardApiService {

    private final Context applicationContext;
    private final SessionManager sessionManager;

    public DashboardApiService(Context context, SessionManager sessionManager) {
        this.applicationContext = context.getApplicationContext();
        this.sessionManager = sessionManager;
    }

    public void loadDashboard(DashboardCallback callback) {
        DashboardResponse response = new DashboardResponse();
        loadSummary(new DashboardCallback() {
            @Override
            public void onSuccess(DashboardResponse summaryResponse) {
                response.setSummary(summaryResponse.getSummary());
                loadOptionalSections(response, callback);
            }

            @Override
            public void onError(DashboardError error) {
                callback.onError(error);
            }
        });
    }

    public void cancelRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_DASHBOARD);
    }

    private void loadSummary(DashboardCallback callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.DASHBOARD_SUMMARY_URL,
                null,
                jsonObject -> {
                    DashboardResponse response = new DashboardResponse();
                    response.setSummary(DashboardSummary.fromJson(jsonObject));
                    callback.onSuccess(response);
                },
                error -> callback.onError(toDashboardError(error))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request);
    }

    private void loadOptionalSections(DashboardResponse response, DashboardCallback callback) {
        final int[] pending = {2};

        loadLowStockAlerts(new SectionCallback<LowStockAlert>() {
            @Override
            public void onSuccess(List<LowStockAlert> result) {
                response.setLowStockAlerts(result);
                completeSection(response, callback, pending);
            }

            @Override
            public void onError(DashboardError error) {
                response.setLowStockError(error.getMessage());
                completeSection(response, callback, pending);
            }
        });

        loadRecentSales(new SectionCallback<RecentSale>() {
            @Override
            public void onSuccess(List<RecentSale> result) {
                response.setRecentSales(result);
                completeSection(response, callback, pending);
            }

            @Override
            public void onError(DashboardError error) {
                response.setRecentSalesError(error.getMessage());
                completeSection(response, callback, pending);
            }
        });
    }

    private void completeSection(DashboardResponse response, DashboardCallback callback, int[] pending) {
        pending[0]--;
        if (pending[0] == 0) {
            callback.onSuccess(response);
        }
    }

    private void loadLowStockAlerts(SectionCallback<LowStockAlert> callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.DASHBOARD_LOW_STOCK_ALERTS_URL,
                null,
                jsonArray -> callback.onSuccess(parseLowStockAlerts(jsonArray)),
                error -> callback.onError(toDashboardError(error))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request);
    }

    private void loadRecentSales(SectionCallback<RecentSale> callback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.DASHBOARD_RECENT_SALES_URL,
                null,
                jsonArray -> callback.onSuccess(parseRecentSales(jsonArray)),
                error -> callback.onError(toDashboardError(error))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(sessionManager);
            }
        };
        enqueue(request);
    }

    private List<LowStockAlert> parseLowStockAlerts(JSONArray jsonArray) {
        List<LowStockAlert> alerts = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                alerts.add(LowStockAlert.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed optional rows rather than failing the whole dashboard.
            }
        }
        return alerts;
    }

    private List<RecentSale> parseRecentSales(JSONArray jsonArray) {
        List<RecentSale> sales = new ArrayList<>();
        for (int index = 0; index < jsonArray.length(); index++) {
            try {
                sales.add(RecentSale.fromJson(jsonArray.getJSONObject(index)));
            } catch (JSONException ignored) {
                // Skip malformed optional rows rather than failing the whole dashboard.
            }
        }
        return sales;
    }

    private void enqueue(Request<?> request) {
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                AppConstants.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(applicationContext).addToRequestQueue(request, AppConstants.REQUEST_TAG_DASHBOARD);
    }

    private DashboardError toDashboardError(VolleyError error) {
        int statusCode = VolleyErrorHelper.getStatusCode(error);
        String message;
        if (statusCode == 401) {
            message = applicationContext.getString(R.string.session_expired);
        } else if (statusCode == 403) {
            message = applicationContext.getString(R.string.permission_denied);
        } else {
            message = VolleyErrorHelper.getMessage(error);
        }
        if (message == null || message.trim().isEmpty()) {
            message = applicationContext.getString(R.string.dashboard_load_failed);
        }
        return new DashboardError(statusCode, message);
    }

    public interface DashboardCallback {
        void onSuccess(DashboardResponse response);

        void onError(DashboardError error);
    }

    private interface SectionCallback<T> {
        void onSuccess(List<T> result);

        void onError(DashboardError error);
    }
}
