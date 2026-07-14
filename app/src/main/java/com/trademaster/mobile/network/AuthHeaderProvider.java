package com.trademaster.mobile.network;

import com.trademaster.mobile.session.SessionManager;

import java.util.HashMap;
import java.util.Map;

public final class AuthHeaderProvider {

    private AuthHeaderProvider() {
    }

    public static Map<String, String> getJsonHeaders(SessionManager sessionManager) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");

        if (sessionManager != null && !sessionManager.getAuthorizationHeader().isEmpty()) {
            headers.put("Authorization", sessionManager.getAuthorizationHeader());
        }
        return headers;
    }

    public static Map<String, String> getJsonHeaders(String rawToken) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        String token = normalizeToken(rawToken);
        if (!token.isEmpty()) {
            headers.put("Authorization", "Bearer " + token);
        }
        return headers;
    }

    private static String normalizeToken(String token) {
        if (token == null) {
            return "";
        }
        String normalized = token.trim();
        if (normalized.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return normalized.substring(7).trim();
        }
        return normalized;
    }
}
