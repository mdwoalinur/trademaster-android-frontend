package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trademaster.mobile.R;
import com.trademaster.mobile.adapter.CustomerAdapter;
import com.trademaster.mobile.databinding.ActivityCustomerListBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.CustomerError;
import com.trademaster.mobile.network.CustomerApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.List;

public class CustomerListActivity extends AppCompatActivity {

    private static final String STATE_QUERY = "state_query";
    private static final long SEARCH_DEBOUNCE_MS = 400L;

    private ActivityCustomerListBinding binding;
    private SessionManager sessionManager;
    private CustomerApiService customerApiService;
    private CustomerAdapter customerAdapter;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private String currentQuery = "";
    private int requestGeneration;
    private boolean loading;
    private boolean hasLoadedContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivityCustomerListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        customerApiService = new CustomerApiService(this, sessionManager);
        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(STATE_QUERY, "");
        }
        setupToolbar();
        setupList();
        setupSearch();
        binding.inputSearch.setText(currentQuery);
        loadCurrent(false);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_QUERY, currentQuery);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        searchHandler.removeCallbacksAndMessages(null);
        if (customerApiService != null) {
            customerApiService.cancelListRequests();
        }
        super.onDestroy();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.customers);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(view -> finish());
        applyToolbarInsets();
    }

    private void applyToolbarInsets() {
        int baseHeight = getResources().getDimensionPixelSize(R.dimen.toolbar_height);
        int basePaddingTop = binding.toolbar.getPaddingTop();
        int basePaddingBottom = binding.toolbar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar, (view, windowInsets) -> {
            int statusBarHeight = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), basePaddingTop + statusBarHeight, view.getPaddingRight(), basePaddingBottom);
            android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            layoutParams.height = baseHeight + statusBarHeight;
            view.setLayoutParams(layoutParams);
            return windowInsets;
        });
    }

    private void setupList() {
        customerAdapter = new CustomerAdapter(customerId -> {
            Intent intent = new Intent(this, CustomerDetailsActivity.class);
            intent.putExtra(CustomerDetailsActivity.EXTRA_CUSTOMER_ID, customerId);
            startActivity(intent);
        });
        binding.recyclerCustomers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerCustomers.setAdapter(customerAdapter);
        binding.swipeRefresh.setOnRefreshListener(() -> loadCurrent(true));
        binding.buttonRetry.setOnClickListener(view -> loadCurrent(false));
    }

    private void setupSearch() {
        binding.inputSearch.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                currentQuery = view.getText() == null ? "" : view.getText().toString().trim();
                searchHandler.removeCallbacksAndMessages(null);
                loadCurrent(false);
                return true;
            }
            return false;
        });
        binding.inputSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String nextQuery = s == null ? "" : s.toString().trim();
                if (nextQuery.equals(currentQuery)) {
                    return;
                }
                currentQuery = nextQuery;
                searchHandler.removeCallbacksAndMessages(null);
                searchHandler.postDelayed(() -> loadCurrent(false), SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void loadCurrent(boolean userRefresh) {
        if (loading) {
            customerApiService.cancelListRequests();
            loading = false;
            binding.swipeRefresh.setRefreshing(false);
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loading = true;
        int generation = ++requestGeneration;
        customerApiService.cancelListRequests();
        showLoadingState(userRefresh);
        CustomerApiService.CustomerListCallback callback = new CustomerApiService.CustomerListCallback() {
            @Override
            public void onSuccess(List<Customer> customers) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                loading = false;
                hasLoadedContent = true;
                customerAdapter.submitList(customers);
                showContentState(customers == null || customers.isEmpty());
            }

            @Override
            public void onError(CustomerError error) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                loading = false;
                handleCustomerError(error);
            }
        };
        if (ValidationUtil.isEmpty(currentQuery)) {
            customerApiService.getCustomers(callback);
        } else {
            customerApiService.searchCustomers(currentQuery, callback);
        }
    }

    private void showLoadingState(boolean userRefresh) {
        binding.errorContainer.setVisibility(android.view.View.GONE);
        binding.emptyContainer.setVisibility(android.view.View.GONE);
        if (!hasLoadedContent && !userRefresh) {
            binding.progressCustomers.setVisibility(android.view.View.VISIBLE);
            binding.swipeRefresh.setVisibility(android.view.View.GONE);
        } else {
            binding.progressCustomers.setVisibility(android.view.View.GONE);
            binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
            binding.swipeRefresh.setRefreshing(true);
        }
    }

    private void showContentState(boolean empty) {
        binding.progressCustomers.setVisibility(android.view.View.GONE);
        binding.errorContainer.setVisibility(android.view.View.GONE);
        binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
        binding.swipeRefresh.setRefreshing(false);
        binding.emptyContainer.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.recyclerCustomers.setVisibility(empty ? android.view.View.GONE : android.view.View.VISIBLE);
        binding.textEmpty.setText(ValidationUtil.isEmpty(currentQuery)
                ? R.string.no_customers_found
                : R.string.no_customers_match_search);
    }

    private void handleCustomerError(CustomerError error) {
        binding.swipeRefresh.setRefreshing(false);
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.customer_load_failed)
                : error.getMessage();
        if (hasLoadedContent) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            binding.progressCustomers.setVisibility(android.view.View.GONE);
            binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
            return;
        }
        binding.progressCustomers.setVisibility(android.view.View.GONE);
        binding.swipeRefresh.setVisibility(android.view.View.GONE);
        binding.emptyContainer.setVisibility(android.view.View.GONE);
        binding.errorContainer.setVisibility(android.view.View.VISIBLE);
        binding.textError.setText(message);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
