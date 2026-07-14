package com.trademaster.mobile.network;

import android.content.Context;
import android.text.TextUtils;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public final class VolleySingleton {

    private static volatile VolleySingleton instance;

    private final RequestQueue requestQueue;

    private VolleySingleton(Context context) {
        Context applicationContext = context.getApplicationContext();
        requestQueue = Volley.newRequestQueue(applicationContext);
    }

    public static VolleySingleton getInstance(Context context) {
        if (instance == null) {
            synchronized (VolleySingleton.class) {
                if (instance == null) {
                    instance = new VolleySingleton(context);
                }
            }
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        return requestQueue;
    }

    public <T> void addToRequestQueue(Request<T> request) {
        requestQueue.add(request);
    }

    public <T> void addToRequestQueue(Request<T> request, String tag) {
        if (!TextUtils.isEmpty(tag)) {
            request.setTag(tag);
        }
        requestQueue.add(request);
    }

    public void cancelAll(String tag) {
        if (!TextUtils.isEmpty(tag)) {
            requestQueue.cancelAll(tag);
        }
    }
}
