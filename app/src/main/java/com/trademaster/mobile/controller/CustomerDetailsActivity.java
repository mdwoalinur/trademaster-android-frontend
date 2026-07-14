package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ActivityCustomerDetailsBinding;
import com.trademaster.mobile.databinding.ItemDetailRowBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.CustomerError;
import com.trademaster.mobile.network.CustomerApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.DateTimeFormatUtil;
import com.trademaster.mobile.util.ImageUrlUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

public class CustomerDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CUSTOMER_ID = "extra_customer_id";

    private ActivityCustomerDetailsBinding binding;
    private SessionManager sessionManager;
    private CustomerApiService customerApiService;
    private long customerId = -1L;
    private boolean loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivityCustomerDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        customerApiService = new CustomerApiService(this, sessionManager);
        setupToolbar();
        customerId = getIntent().getLongExtra(EXTRA_CUSTOMER_ID, -1L);
        binding.buttonRetry.setOnClickListener(view -> loadCustomer());
        if (customerId <= 0L) {
            showError(getString(R.string.invalid_customer));
        } else {
            loadCustomer();
        }
    }

    @Override
    protected void onDestroy() {
        if (customerApiService != null) {
            customerApiService.cancelDetailsRequests();
        }
        super.onDestroy();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.customer_details);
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

    private void loadCustomer() {
        if (loading) {
            return;
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loading = true;
        showLoading();
        customerApiService.cancelDetailsRequests();
        customerApiService.getCustomerById(customerId, new CustomerApiService.CustomerCallback() {
            @Override
            public void onSuccess(Customer customer) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                bindCustomer(customer);
                showContent();
            }

            @Override
            public void onError(CustomerError error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                handleCustomerError(error);
            }
        });
    }

    private void bindCustomer(Customer customer) {
        binding.textCustomerName.setText(display(customer.getCustomerName(), getString(R.string.unknown_customer)));
        binding.textCustomerType.setText(StatusFormatUtil.format(customer.getCustomerType()));
        binding.textStatus.setText(formatStatus(customer.getStatus()));
        String photoUrl = ImageUrlUtil.resolveCustomerPhotoUrl(customer.getPhotoUrl());
        if (ValidationUtil.isEmpty(photoUrl)) {
            Glide.with(binding.imageCustomer).clear(binding.imageCustomer);
            binding.imageCustomer.setImageResource(R.drawable.ic_customer_placeholder);
        } else {
            Glide.with(binding.imageCustomer)
                    .load(photoUrl)
                    .placeholder(R.drawable.ic_customer_placeholder)
                    .error(R.drawable.ic_customer_placeholder)
                    .into(binding.imageCustomer);
        }

        binding.listContactInfo.removeAllViews();
        binding.listAddressInfo.removeAllViews();
        binding.listFinancialInfo.removeAllViews();
        binding.listMetadataInfo.removeAllViews();

        addRow(binding.listContactInfo, R.string.customer_code, customer.getCustomerCode());
        addRow(binding.listContactInfo, R.string.email, customer.getEmail());
        addRow(binding.listContactInfo, R.string.phone, customer.getPhone());
        addRow(binding.listContactInfo, R.string.mobile, customer.getMobile());
        addRow(binding.listContactInfo, R.string.tax_number, customer.getGstNumber());

        addRow(binding.listAddressInfo, R.string.address, customer.getAddress());
        addRow(binding.listAddressInfo, R.string.city, customer.getCity());
        addRow(binding.listAddressInfo, R.string.state, customer.getState());
        addRow(binding.listAddressInfo, R.string.postal_code, customer.getPostalCode());
        addRow(binding.listAddressInfo, R.string.country, customer.getCountry());

        addRow(binding.listFinancialInfo, R.string.credit_limit, NumberFormatUtil.formatAmount(customer.getCreditLimit()));
        addRow(binding.listFinancialInfo, R.string.opening_balance, NumberFormatUtil.formatAmount(customer.getOpeningBalance()));
        addRow(binding.listFinancialInfo, R.string.current_balance, NumberFormatUtil.formatAmount(customer.getCurrentBalance()));

        addRow(binding.listMetadataInfo, R.string.created_at, DateTimeFormatUtil.formatBackendDateTime(customer.getCreatedAt()));
        addRow(binding.listMetadataInfo, R.string.updated_at, DateTimeFormatUtil.formatBackendDateTime(customer.getUpdatedAt()));
    }

    private void addRow(android.view.ViewGroup parent, int labelResId, String value) {
        if (ValidationUtil.isEmpty(value) || getString(R.string.unavailable).equals(value) || "-".equals(value)) {
            return;
        }
        ItemDetailRowBinding rowBinding = ItemDetailRowBinding.inflate(getLayoutInflater(), parent, false);
        rowBinding.textLabel.setText(labelResId);
        rowBinding.textValue.setText(value);
        parent.addView(rowBinding.getRoot());
    }

    private void showLoading() {
        binding.progressCustomer.setVisibility(View.VISIBLE);
        binding.contentScroll.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
    }

    private void showContent() {
        binding.progressCustomer.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
        binding.contentScroll.setVisibility(View.VISIBLE);
    }

    private void handleCustomerError(CustomerError error) {
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.customer_details_load_failed)
                : error.getMessage();
        showError(message);
    }

    private void showError(String message) {
        binding.progressCustomer.setVisibility(View.GONE);
        binding.contentScroll.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.VISIBLE);
        binding.textError.setText(message);
    }

    private String display(String value, String fallback) {
        return ValidationUtil.isEmpty(value) ? fallback : value;
    }

    private String formatStatus(Boolean status) {
        if (status == null) {
            return getString(R.string.unavailable);
        }
        return getString(status ? R.string.active : R.string.inactive);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
