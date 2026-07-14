package com.trademaster.mobile.network;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.trademaster.mobile.R;
import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.AuthenticatedUser;
import com.trademaster.mobile.model.LoginRequest;
import com.trademaster.mobile.model.LoginResponse;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

public class AuthApiService {

    private final Context applicationContext;

    public AuthApiService(Context context) {
        applicationContext = context.getApplicationContext();
    }

    public void login(String username, String password, AuthCallback<LoginResponse> callback) {
        JSONObject body;
        try {
            body = new LoginRequest(username, password).toJson();
        } catch (JSONException exception) {
            callback.onError(applicationContext.getString(R.string.login_failed));
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.AUTH_LOGIN_URL,
                body,
                response -> handleLoginResponse(response, callback),
                error -> callback.onError(VolleyErrorHelper.getMessage(error))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders("");
            }
        };

        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                AppConstants.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(applicationContext).addToRequestQueue(request, AppConstants.REQUEST_TAG_AUTH);
    }

    public void cancelAuthRequests() {
        VolleySingleton.getInstance(applicationContext).cancelAll(AppConstants.REQUEST_TAG_AUTH);
    }

    private void handleLoginResponse(JSONObject response, AuthCallback<LoginResponse> callback) {
        LoginResponse loginResponse = LoginResponse.fromJson(response);
        if (!loginResponse.isComplete()) {
            callback.onError(applicationContext.getString(R.string.login_failed));
            return;
        }

        fetchCurrentUser(loginResponse.getToken(), new AuthCallback<AuthenticatedUser>() {
            @Override
            public void onSuccess(AuthenticatedUser result) {
                if (result == null || !result.hasRequiredSessionFields()) {
                    callback.onError(applicationContext.getString(R.string.login_failed));
                    return;
                }
                loginResponse.setUser(result);
                callback.onSuccess(loginResponse);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    private void fetchCurrentUser(String token, AuthCallback<AuthenticatedUser> callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConfig.AUTH_ME_URL,
                null,
                response -> callback.onSuccess(AuthenticatedUser.fromJson(response)),
                error -> callback.onError(VolleyErrorHelper.getMessage(error))
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return AuthHeaderProvider.getJsonHeaders(token);
            }
        };

        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(
                AppConstants.DEFAULT_TIMEOUT_MS,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        VolleySingleton.getInstance(applicationContext).addToRequestQueue(request, AppConstants.REQUEST_TAG_AUTH);
    }

    public interface AuthCallback<T> {
        void onSuccess(T result);

        void onError(String message);
    }
}
