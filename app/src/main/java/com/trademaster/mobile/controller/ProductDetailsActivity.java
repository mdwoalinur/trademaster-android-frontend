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
import com.trademaster.mobile.databinding.ActivityProductDetailsBinding;
import com.trademaster.mobile.databinding.ItemDetailRowBinding;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.model.ProductError;
import com.trademaster.mobile.network.ProductApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.DateTimeFormatUtil;
import com.trademaster.mobile.util.ImageUrlUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

public class ProductDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "extra_product_id";

    private ActivityProductDetailsBinding binding;
    private SessionManager sessionManager;
    private ProductApiService productApiService;
    private long productId = -1L;
    private boolean loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivityProductDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        productApiService = new ProductApiService(this, sessionManager);
        setupToolbar();
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1L);
        binding.buttonRetry.setOnClickListener(view -> loadProduct());
        if (productId <= 0L) {
            showError(getString(R.string.invalid_product));
        } else {
            loadProduct();
        }
    }

    @Override
    protected void onDestroy() {
        if (productApiService != null) {
            productApiService.cancelDetailsRequests();
        }
        super.onDestroy();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.product_details);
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

    private void loadProduct() {
        if (loading) {
            return;
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loading = true;
        showLoading();
        productApiService.cancelDetailsRequests();
        productApiService.getProductById(productId, new ProductApiService.ProductCallback() {
            @Override
            public void onSuccess(Product product) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                bindProduct(product);
                showContent();
            }

            @Override
            public void onError(ProductError error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                handleProductError(error);
            }
        });
    }

    private void bindProduct(Product product) {
        binding.textProductName.setText(display(product.getProductName(), getString(R.string.unknown_product)));
        binding.textStatus.setText(StatusFormatUtil.format(product.getStatus()));
        String resolvedImageUrl = ImageUrlUtil.resolveProductImageUrl(product.getImageUrl());
        if (ValidationUtil.isEmpty(resolvedImageUrl)) {
            Glide.with(binding.imageProduct).clear(binding.imageProduct);
            binding.imageProduct.setImageResource(R.drawable.ic_product_placeholder);
        } else {
            Glide.with(binding.imageProduct)
                    .load(resolvedImageUrl)
                    .placeholder(R.drawable.ic_product_placeholder)
                    .error(R.drawable.ic_product_placeholder)
                    .into(binding.imageProduct);
        }

        binding.listProductInfo.removeAllViews();
        binding.listInventoryInfo.removeAllViews();
        addRow(binding.listProductInfo, R.string.product_code, product.getProductCode());
        addRow(binding.listProductInfo, R.string.sku, product.getSku());
        addRow(binding.listProductInfo, R.string.unit, product.getSelectUnit());
        addRow(binding.listProductInfo, R.string.selling_price, NumberFormatUtil.formatAmount(product.getSellingPrice()));
        addRow(binding.listProductInfo, R.string.purchase_price, NumberFormatUtil.formatAmount(product.getBuyingPrice()));
        addRow(binding.listProductInfo, R.string.tax_rate, NumberFormatUtil.formatAmount(product.getTaxRate()));
        addRow(binding.listInventoryInfo, R.string.minimum_stock, NumberFormatUtil.formatQuantity(product.getMinStockLevel()));
        addRow(binding.listInventoryInfo, R.string.maximum_stock, NumberFormatUtil.formatQuantity(product.getMaxStockLevel()));
        addRow(binding.listInventoryInfo, R.string.reorder_level, NumberFormatUtil.formatQuantity(product.getReorderLevel()));
        addRow(binding.listProductInfo, R.string.created_at, DateTimeFormatUtil.formatBackendDateTime(product.getCreatedAt()));
        addRow(binding.listProductInfo, R.string.updated_at, DateTimeFormatUtil.formatBackendDateTime(product.getUpdatedAt()));
        bindDescription(product.getDescription());
    }

    private void bindDescription(String description) {
        if (ValidationUtil.isEmpty(description)) {
            binding.descriptionCard.setVisibility(View.GONE);
            return;
        }
        binding.descriptionCard.setVisibility(View.VISIBLE);
        binding.textDescription.setText(description);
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
        binding.progressProduct.setVisibility(View.VISIBLE);
        binding.contentScroll.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
    }

    private void showContent() {
        binding.progressProduct.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
        binding.contentScroll.setVisibility(View.VISIBLE);
    }

    private void handleProductError(ProductError error) {
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.product_details_load_failed)
                : error.getMessage();
        showError(message);
    }

    private void showError(String message) {
        binding.progressProduct.setVisibility(View.GONE);
        binding.contentScroll.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.VISIBLE);
        binding.textError.setText(message);
    }

    private String display(String value, String fallback) {
        return ValidationUtil.isEmpty(value) ? fallback : value;
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
