package com.trademaster.mobile.model;

import org.json.JSONObject;

public class LoginResponse {

    private String token;
    private AuthenticatedUser user;

    public static LoginResponse fromJson(JSONObject jsonObject) {
        LoginResponse response = new LoginResponse();
        response.setToken(readString(jsonObject, "token"));
        response.setUser(AuthenticatedUser.fromJson(jsonObject));
        return response;
    }

    private static String readString(JSONObject jsonObject, String key) {
        if (jsonObject.isNull(key)) {
            return "";
        }
        return jsonObject.optString(key, "");
    }

    public boolean isComplete() {
        return token != null
                && !token.trim().isEmpty()
                && user != null
                && user.hasRequiredSessionFields();
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public AuthenticatedUser getUser() {
        return user;
    }

    public void setUser(AuthenticatedUser user) {
        this.user = user;
    }
}
