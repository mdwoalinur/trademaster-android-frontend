package com.trademaster.mobile.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.trademaster.mobile.constants.AppConstants;
import com.trademaster.mobile.model.AuthenticatedUser;
import com.trademaster.mobile.model.LoginResponse;

public class SessionManager {

    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_COMPANY_ID = "company_id";
    private static final String KEY_LOGGED_IN = "logged_in";

    private final SharedPreferences sharedPreferences;

    public SessionManager(Context context) {
        sharedPreferences = context.getApplicationContext().getSharedPreferences(
                AppConstants.PREFS_NAME,
                Context.MODE_PRIVATE
        );
    }

    public void saveSession(
            String authToken,
            String userId,
            String userName,
            String userEmail,
            String role,
            String companyId
    ) {
        String normalizedToken = normalizeToken(authToken);
        boolean hasAuthToken = !normalizedToken.isEmpty();

        sharedPreferences.edit()
                .putString(KEY_AUTH_TOKEN, normalizedToken)
                .putString(KEY_USER_ID, normalize(userId))
                .putString(KEY_USER_NAME, normalize(userName))
                .putString(KEY_USER_EMAIL, normalize(userEmail))
                .putString(KEY_ROLE, normalize(role))
                .putString(KEY_COMPANY_ID, normalize(companyId))
                .putBoolean(KEY_LOGGED_IN, hasAuthToken)
                .apply();
    }

    public boolean saveSession(LoginResponse loginResponse) {
        if (loginResponse == null || !loginResponse.isComplete()) {
            return false;
        }

        AuthenticatedUser user = loginResponse.getUser();
        saveSession(
                loginResponse.getToken(),
                String.valueOf(user.getUserId()),
                user.getDisplayName(),
                user.getEmail(),
                resolveRole(user),
                ""
        );
        return isLoggedIn();
    }

    public String getAuthToken() {
        return normalizeToken(getStringValue(KEY_AUTH_TOKEN));
    }

    public String getUserId() {
        return getStringValue(KEY_USER_ID);
    }

    public String getUserName() {
        return getStringValue(KEY_USER_NAME);
    }

    public String getUserEmail() {
        return getStringValue(KEY_USER_EMAIL);
    }

    public String getRole() {
        return getStringValue(KEY_ROLE);
    }

    public String getCompanyId() {
        return getStringValue(KEY_COMPANY_ID);
    }

    public boolean isLoggedIn() {
        String authToken = getAuthToken();
        return !AppConstants.DEBUG_FORCE_LOGGED_OUT
                && sharedPreferences.getBoolean(KEY_LOGGED_IN, false)
                && !authToken.trim().isEmpty();
    }

    public String getAuthorizationHeader() {
        String authToken = getAuthToken();
        if (authToken.isEmpty()) {
            return "";
        }
        return "Bearer " + authToken;
    }

    public void clearSession() {
        sharedPreferences.edit()
                .remove(KEY_AUTH_TOKEN)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_ROLE)
                .remove(KEY_COMPANY_ID)
                .remove(KEY_LOGGED_IN)
                .apply();
    }

    private String getStringValue(String key) {
        return normalize(sharedPreferences.getString(key, ""));
    }

    private String normalize(String value) {
        return value == null ? "" : value;
    }

    private String normalizeToken(String token) {
        if (token == null) {
            return "";
        }
        String normalized = token.trim();
        if (normalized.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return normalized.substring(7).trim();
        }
        return normalized;
    }

    private String resolveRole(AuthenticatedUser user) {
        if (user.getRoleDisplayName() != null && !user.getRoleDisplayName().trim().isEmpty()) {
            return user.getRoleDisplayName();
        }
        return user.getRoleName();
    }
}
