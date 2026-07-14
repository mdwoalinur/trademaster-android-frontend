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
import com.trademaster.mobile.adapter.SaleAdapter;
import com.trademaster.mobile.databinding.ActivitySaleListBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.CustomerError;
import com.trademaster.mobile.model.Sale;
import com.trademaster.mobile.model.SaleError;
import com.trademaster.mobile.network.CustomerApiService;
import com.trademaster.mobile.network.SaleApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SaleListActivity extends AppCompatActivity {

    private static final String STATE_QUERY = "state_query";
    private static final long SEARCH_DEBOUNCE_MS = 400L;

    private ActivitySaleListBinding binding;
    private SessionManager sessionManager;
    private SaleApiService saleApiService;
    private CustomerApiService customerApiService;
    private SaleAdapter saleAdapter;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private final List<Sale> allSales = new ArrayList<>();
    private final Map<Long, Customer> customerMap = new HashMap<>();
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

        binding = ActivitySaleListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        saleApiService = new SaleApiService(this, sessionManager);
        customerApiService = new CustomerApiService(this, sessionManager);
        if (savedInstanceState != null) {
            currentQuery = savedInstanceState.getString(STATE_QUERY, "");
        }
        setupToolbar();
        setupList();
        setupSearch();
        binding.inputSearch.setText(currentQuery);
        loadSales(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasLoadedContent) {
            loadSales(true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_QUERY, currentQuery);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        searchHandler.removeCallbacksAndMessages(null);
        if (saleApiService != null) {
            saleApiService.cancelListRequests();
        }
        if (customerApiService != null) {
            customerApiService.cancelListRequests();
        }
        super.onDestroy();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.sales);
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
        saleAdapter = new SaleAdapter(saleId -> {
            Intent intent = new Intent(this, SaleDetailsActivity.class);
            intent.putExtra(SaleDetailsActivity.EXTRA_SALE_ID, saleId);
            startActivity(intent);
        });
        binding.recyclerSales.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerSales.setAdapter(saleAdapter);
        binding.swipeRefresh.setOnRefreshListener(() -> loadSales(true));
        binding.buttonRetry.setOnClickListener(view -> loadSales(false));
        binding.buttonCreateSale.setOnClickListener(view -> startActivity(new Intent(this, CreateSaleActivity.class)));
    }

    private void setupSearch() {
        binding.inputSearch.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                currentQuery = view.getText() == null ? "" : view.getText().toString().trim();
                searchHandler.removeCallbacksAndMessages(null);
                applyCurrentFilter();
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
                searchHandler.postDelayed(() -> applyCurrentFilter(), SEARCH_DEBOUNCE_MS);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void loadSales(boolean userRefresh) {
        if (loading) {
            saleApiService.cancelListRequests();
            customerApiService.cancelListRequests();
            binding.swipeRefresh.setRefreshing(false);
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loading = true;
        int generation = ++requestGeneration;
        showLoadingState(userRefresh);
        customerApiService.getCustomers(new CustomerApiService.CustomerListCallback() {
            @Override
            public void onSuccess(List<Customer> customers) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                customerMap.clear();
                if (customers != null) {
                    for (Customer customer : customers) {
                        if (customer.getCustomerId() != null) {
                            customerMap.put(customer.getCustomerId(), customer);
                        }
                    }
                }
                loadSalesOnly(generation);
            }

            @Override
            public void onError(CustomerError error) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                loadSalesOnly(generation);
            }
        });
    }

    private void loadSalesOnly(int generation) {
        saleApiService.getSales(new SaleApiService.SaleListCallback() {
            @Override
            public void onSuccess(List<Sale> sales) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                loading = false;
                hasLoadedContent = true;
                allSales.clear();
                if (sales != null) {
                    allSales.addAll(sales);
                }
                applyCurrentFilter();
            }

            @Override
            public void onError(SaleError error) {
                if (isFinishing() || isDestroyed() || generation != requestGeneration) {
                    return;
                }
                loading = false;
                handleSaleError(error);
            }
        });
    }

    private void applyCurrentFilter() {
        List<Sale> visibleSales = new ArrayList<>();
        if (ValidationUtil.isEmpty(currentQuery)) {
            visibleSales.addAll(allSales);
        } else {
            String normalizedQuery = currentQuery.toLowerCase(Locale.getDefault());
            for (Sale sale : allSales) {
                if (matches(sale, normalizedQuery)) {
                    visibleSales.add(sale);
                }
            }
        }
        saleAdapter.submitList(visibleSales, customerMap);
        showContentState(visibleSales.isEmpty());
    }

    private boolean matches(Sale sale, String normalizedQuery) {
        if (sale == null) {
            return false;
        }
        return contains(sale.getInvoiceNo(), normalizedQuery)
                || contains(sale.getStatus(), normalizedQuery)
                || contains(sale.getPaymentStatus(), normalizedQuery)
                || contains(resolveCustomerName(sale.getCustomerId()), normalizedQuery)
                || (sale.getCustomerId() != null && String.valueOf(sale.getCustomerId()).contains(normalizedQuery));
    }

    private boolean contains(String value, String normalizedQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(normalizedQuery);
    }

    private String resolveCustomerName(Long customerId) {
        if (customerId == null) {
            return null;
        }
        Customer customer = customerMap.get(customerId);
        return customer == null ? null : customer.getCustomerName();
    }

    private void showLoadingState(boolean userRefresh) {
        binding.errorContainer.setVisibility(android.view.View.GONE);
        binding.emptyContainer.setVisibility(android.view.View.GONE);
        if (!hasLoadedContent && !userRefresh) {
            binding.progressSales.setVisibility(android.view.View.VISIBLE);
            binding.swipeRefresh.setVisibility(android.view.View.GONE);
        } else {
            binding.progressSales.setVisibility(android.view.View.GONE);
            binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
            binding.swipeRefresh.setRefreshing(true);
        }
    }

    private void showContentState(boolean empty) {
        binding.progressSales.setVisibility(android.view.View.GONE);
        binding.errorContainer.setVisibility(android.view.View.GONE);
        binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
        binding.swipeRefresh.setRefreshing(false);
        binding.emptyContainer.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
        binding.recyclerSales.setVisibility(empty ? android.view.View.GONE : android.view.View.VISIBLE);
        binding.textEmpty.setText(ValidationUtil.isEmpty(currentQuery)
                ? R.string.no_sales_found
                : R.string.no_sales_match_search);
    }

    private void handleSaleError(SaleError error) {
        binding.swipeRefresh.setRefreshing(false);
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.sale_load_failed)
                : error.getMessage();
        if (hasLoadedContent) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            binding.progressSales.setVisibility(android.view.View.GONE);
            binding.swipeRefresh.setVisibility(android.view.View.VISIBLE);
            return;
        }
        binding.progressSales.setVisibility(android.view.View.GONE);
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
