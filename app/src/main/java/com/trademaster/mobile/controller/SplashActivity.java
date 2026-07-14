package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.trademaster.mobile.databinding.ActivitySplashBinding;
import com.trademaster.mobile.session.SessionManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private ActivitySplashBinding binding;
    private boolean hasNavigated;

    private final Runnable routeRunnable = new Runnable() {
        @Override
        public void run() {
            routeFromSession();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        handler.postDelayed(routeRunnable, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(routeRunnable);
        super.onDestroy();
    }

    private void routeFromSession() {
        if (hasNavigated || isFinishing() || isDestroyed()) {
            return;
        }

        hasNavigated = true;
        SessionManager sessionManager = new SessionManager(this);
        Class<?> destination = sessionManager.isLoggedIn()
                ? MainActivity.class
                : LoginActivity.class;
        startActivity(new Intent(this, destination));
        finish();
    }
}
