package com.trademaster.mobile.network;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.trademaster.mobile.model.ApiErrorResponse;

import org.json.JSONException;

import java.nio.charset.StandardCharsets;

public final class VolleyErrorHelper {

    private VolleyErrorHelper() {
    }

    public static String getMessage(VolleyError error) {
        if (error == null) {
            return "Something went wrong. Please try again.";
        }

        String serverMessage = readServerMessage(error);
        if (!serverMessage.isEmpty()) {
            return serverMessage;
        }

        if (error instanceof TimeoutError) {
            return "The request timed out. Please try again.";
        }
        if (error instanceof NoConnectionError) {
            return "No internet connection is available.";
        }
        if (error instanceof AuthFailureError) {
            return "Your session could not be verified. Please sign in again.";
        }
        if (error instanceof ServerError) {
            return "The server could not process the request.";
        }
        if (error instanceof NetworkError) {
            return "A network error occurred. Please check your connection.";
        }
        if (error instanceof ParseError) {
            return "The server response could not be read.";
        }
        return "Something went wrong. Please try again.";
    }

    public static int getStatusCode(VolleyError error) {
        if (error == null || error.networkResponse == null) {
            return 0;
        }
        return error.networkResponse.statusCode;
    }

    private static String readServerMessage(VolleyError error) {
        if (error.networkResponse == null || error.networkResponse.data == null) {
            return "";
        }

        String responseBody = new String(error.networkResponse.data, StandardCharsets.UTF_8).trim();
        String jsonMessage = readJsonMessage(responseBody);
        if (!jsonMessage.isEmpty()) {
            return jsonMessage;
        }
        if (responseBody.startsWith("{") || responseBody.startsWith("[")) {
            return "";
        }
        return responseBody.length() > 180 ? responseBody.substring(0, 180) : responseBody;
    }

    private static String readJsonMessage(String responseBody) {
        try {
            ApiErrorResponse response = ApiErrorResponse.fromJson(responseBody);
            String message = response.getDisplayMessage().trim();
            if (!message.isEmpty()) {
                return message;
            }
        } catch (JSONException ignored) {
            return "";
        }
        return "";
    }
}
