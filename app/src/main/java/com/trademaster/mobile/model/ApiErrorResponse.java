package com.trademaster.mobile.model;

import org.json.JSONException;
import org.json.JSONObject;

public class ApiErrorResponse {

    private String message;
    private String error;
    private int status;
    private String path;

    public static ApiErrorResponse fromJson(String responseBody) throws JSONException {
        JSONObject jsonObject = new JSONObject(responseBody);
        ApiErrorResponse response = new ApiErrorResponse();
        response.setMessage(readString(jsonObject, "message"));
        response.setError(readString(jsonObject, "error"));
        response.setStatus(jsonObject.optInt("status", 0));
        response.setPath(readString(jsonObject, "path"));
        return response;
    }

    private static String readString(JSONObject jsonObject, String key) {
        if (jsonObject.isNull(key)) {
            return "";
        }
        return jsonObject.optString(key, "");
    }

    public String getDisplayMessage() {
        if (message != null && !message.trim().isEmpty()) {
            return message;
        }
        return error == null ? "" : error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
