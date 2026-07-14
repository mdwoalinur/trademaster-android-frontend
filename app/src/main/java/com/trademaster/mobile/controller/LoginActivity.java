package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.trademaster.mobile.databinding.ActivityLoginBinding;
import com.trademaster.mobile.model.LoginResponse;
import com.trademaster.mobile.network.AuthApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.NetworkUtil;
import com.trademaster.mobile.util.ValidationUtil;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthApiService authApiService;
    private SessionManager sessionManager;
    private boolean loginInProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authApiService = new AuthApiService(this);
        sessionManager = new SessionManager(this);
        binding.buttonSignIn.setOnClickListener(view -> attemptLogin());
        binding.inputPassword.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
        setLoading(false);
    }

    @Override
    protected void onDestroy() {
        if (authApiService != null) {
            authApiService.cancelAuthRequests();
        }
        super.onDestroy();
    }

    private void attemptLogin() {
        if (loginInProgress) {
            return;
        }

        String username = getInputText(binding.inputEmail).trim();
        String password = getInputText(binding.inputPassword);
        clearFieldErrors();

        if (!validateInput(username, password)) {
            return;
        }

        if (!NetworkUtil.isNetworkAvailable(this)) {
            showMessage(getString(com.trademaster.mobile.R.string.network_unavailable));
            return;
        }

        hideKeyboard();
        setLoading(true);
        authApiService.login(username, password, new AuthApiService.AuthCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (!sessionManager.saveSession(result)) {
                    setLoading(false);
                    showMessage(getString(com.trademaster.mobile.R.string.login_failed));
                    return;
                }
                navigateToMain();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                showMessage(resolveErrorMessage(message));
            }
        });
    }

    private boolean validateInput(String username, String password) {
        boolean valid = true;
        if (ValidationUtil.isEmpty(username)) {
            binding.inputEmailLayout.setError(getString(com.trademaster.mobile.R.string.login_identifier_required));
            valid = false;
        }
        if (password == null || password.isEmpty()) {
            binding.inputPasswordLayout.setError(getString(com.trademaster.mobile.R.string.password_required));
            valid = false;
        }
        return valid;
    }

    private void clearFieldErrors() {
        binding.inputEmailLayout.setError(null);
        binding.inputPasswordLayout.setError(null);
    }

    private void setLoading(boolean loading) {
        loginInProgress = loading;
        binding.buttonSignIn.setEnabled(!loading);
        binding.buttonSignIn.setText(loading
                ? com.trademaster.mobile.R.string.signing_in
                : com.trademaster.mobile.R.string.sign_in);
        binding.progressLogin.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void hideKeyboard() {
        View focusedView = getCurrentFocus();
        if (focusedView == null) {
            return;
        }
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
        }
    }

    private String getInputText(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private String resolveErrorMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            return getString(com.trademaster.mobile.R.string.login_failed);
        }
        return message;
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
