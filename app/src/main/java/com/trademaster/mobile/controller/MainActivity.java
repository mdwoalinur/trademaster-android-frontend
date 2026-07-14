package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ActivityMainBinding;
import com.trademaster.mobile.databinding.ItemLowStockAlertBinding;
import com.trademaster.mobile.databinding.ItemRecentSaleBinding;
import com.trademaster.mobile.model.DashboardError;
import com.trademaster.mobile.model.DashboardResponse;
import com.trademaster.mobile.model.DashboardStat;
import com.trademaster.mobile.model.DashboardSummary;
import com.trademaster.mobile.model.LowStockAlert;
import com.trademaster.mobile.model.RecentSale;
import com.trademaster.mobile.network.DashboardApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.DateTimeFormatUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textview.MaterialTextView;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int DASHBOARD_PREVIEW_LIMIT = 5;

    private ActivityMainBinding binding;
    private SessionManager sessionManager;
    private DashboardApiService dashboardApiService;
    private boolean loadingDashboard;
    private boolean hasLoadedContent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dashboardApiService = new DashboardApiService(this, sessionManager);
        setupToolbar();
        setupActions();
        bindGreeting();
        loadDashboard(false);
    }

    @Override
    protected void onStop() {
        if (dashboardApiService != null) {
            dashboardApiService.cancelRequests();
        }
        loadingDashboard = false;
        if (binding != null) {
            binding.swipeRefresh.setRefreshing(false);
        }
        super.onStop();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            loadDashboard(true);
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.dashboard);
        }
        applyToolbarInsets();
    }

    private void setupActions() {
        binding.swipeRefresh.setOnRefreshListener(() -> loadDashboard(true));
        binding.buttonRetry.setOnClickListener(view -> loadDashboard(false));
        binding.buttonProducts.setOnClickListener(view -> startActivity(new Intent(this, ProductListActivity.class)));
        binding.buttonCustomers.setOnClickListener(view -> startActivity(new Intent(this, CustomerListActivity.class)));
        binding.buttonSales.setOnClickListener(view -> startActivity(new Intent(this, SaleListActivity.class)));
        binding.buttonStock.setOnClickListener(view -> showComingSoon(getString(R.string.stock)));
        binding.buttonExpenses.setOnClickListener(view -> showComingSoon(getString(R.string.expenses)));
        binding.buttonPayments.setOnClickListener(view -> showComingSoon(getString(R.string.payments)));
        binding.buttonViewAllLowStock.setOnClickListener(view -> showMessage(R.string.view_all_low_stock_message));
        binding.buttonViewAllRecentSales.setOnClickListener(view -> showMessage(R.string.view_all_sales_message));
    }

    private void applyToolbarInsets() {
        int baseHeight = getResources().getDimensionPixelSize(R.dimen.toolbar_height);
        int basePaddingTop = binding.toolbar.getPaddingTop();
        int basePaddingBottom = binding.toolbar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar, (view, windowInsets) -> {
            int statusBarHeight = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(
                    view.getPaddingLeft(),
                    basePaddingTop + statusBarHeight,
                    view.getPaddingRight(),
                    basePaddingBottom
            );
            android.view.ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
            layoutParams.height = baseHeight + statusBarHeight;
            view.setLayoutParams(layoutParams);
            return windowInsets;
        });
    }

    private void bindGreeting() {
        String userName = sessionManager.getUserName();
        if (ValidationUtil.isEmpty(userName)) {
            userName = sessionManager.getUserId();
        }
        binding.textWelcomeUser.setText(getString(R.string.welcome_user, userName));
        bindOptionalText(binding.textUserRole, formatOptionalLabel(R.string.role_label, sessionManager.getRole()));
    }

    private void loadDashboard(boolean userRefresh) {
        if (loadingDashboard) {
            binding.swipeRefresh.setRefreshing(false);
            return;
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        loadingDashboard = true;
        showLoadingState(userRefresh);
        dashboardApiService.loadDashboard(new DashboardApiService.DashboardCallback() {
            @Override
            public void onSuccess(DashboardResponse response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loadingDashboard = false;
                bindDashboard(response);
                showContentState();
            }

            @Override
            public void onError(DashboardError error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loadingDashboard = false;
                handleDashboardError(error);
            }
        });
    }

    private void bindDashboard(DashboardResponse response) {
        hasLoadedContent = true;
        bindSummary(response.getSummary());
        bindLowStockAlerts(response);
        bindRecentSales(response);
        bindOptionalSectionState(binding.textLowStockEmpty, response.getLowStockAlerts().isEmpty(),
                response.getLowStockError(), R.string.no_low_stock_alerts);
        bindOptionalSectionState(binding.textRecentSalesEmpty, response.getRecentSales().isEmpty(),
                response.getRecentSalesError(), R.string.no_recent_sales);
        binding.textLastUpdated.setText(getString(
                R.string.last_updated,
                DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date())
        ));
    }

    private void bindLowStockAlerts(DashboardResponse response) {
        binding.listLowStock.removeAllViews();
        List<LowStockAlert> previewItems = copyPreview(response.getLowStockAlerts());
        for (LowStockAlert alert : previewItems) {
            ItemLowStockAlertBinding itemBinding = ItemLowStockAlertBinding.inflate(
                    getLayoutInflater(),
                    binding.listLowStock,
                    false
            );
            itemBinding.textProductName.setText(display(alert.getProductName()));
            itemBinding.textWarehouseName.setText(display(alert.getWarehouseName()));
            itemBinding.textQuantity.setText(getString(
                    R.string.stock_quantity_format,
                    NumberFormatUtil.formatQuantity(alert.getCurrentQuantity()),
                    NumberFormatUtil.formatQuantity(alert.getReorderLevel())
            ));
            binding.listLowStock.addView(itemBinding.getRoot());
        }
        binding.buttonViewAllLowStock.setVisibility(response.getLowStockAlerts().size() > DASHBOARD_PREVIEW_LIMIT
                ? View.VISIBLE
                : View.GONE);
    }

    private void bindRecentSales(DashboardResponse response) {
        binding.listRecentSales.removeAllViews();
        List<RecentSale> previewItems = copyPreview(response.getRecentSales());
        for (RecentSale sale : previewItems) {
            ItemRecentSaleBinding itemBinding = ItemRecentSaleBinding.inflate(
                    getLayoutInflater(),
                    binding.listRecentSales,
                    false
            );
            itemBinding.textInvoiceNo.setText(display(sale.getInvoiceNo()));
            itemBinding.textCustomer.setText(getString(
                    R.string.customer_id_format,
                    sale.getCustomerId() == null ? getString(R.string.unavailable) : String.valueOf(sale.getCustomerId())
            ));
            itemBinding.textSaleDate.setText(DateTimeFormatUtil.formatBackendDateTime(sale.getSaleDate()));
            itemBinding.textAmount.setText(NumberFormatUtil.formatAmount(sale.getTotalAmount()));
            itemBinding.textStatus.setText(StatusFormatUtil.format(resolveSaleStatus(sale)));
            itemBinding.textAmountStatus.setText(getString(
                    R.string.amount_status_format,
                    NumberFormatUtil.formatAmount(sale.getTotalAmount()),
                    StatusFormatUtil.format(resolveSaleStatus(sale))
            ));
            binding.listRecentSales.addView(itemBinding.getRoot());
        }
        binding.buttonViewAllRecentSales.setVisibility(response.getRecentSales().size() > DASHBOARD_PREVIEW_LIMIT
                ? View.VISIBLE
                : View.GONE);
    }

    private void bindSummary(DashboardSummary summary) {
        binding.summaryGrid.removeAllViews();
        if (summary == null || !summary.hasAnyValue()) {
            return;
        }

        List<DashboardStat> stats = new ArrayList<>();
        if (summary.getTotalProducts() != null) {
            stats.add(new DashboardStat(getString(R.string.total_products), NumberFormatUtil.formatWhole(summary.getTotalProducts()), R.drawable.ic_dashboard_products));
        }
        if (summary.getTotalStockValue() != null) {
            stats.add(new DashboardStat(getString(R.string.total_stock_value), NumberFormatUtil.formatAmount(summary.getTotalStockValue()), R.drawable.ic_dashboard_value));
        }
        if (summary.getTodaysSales() != null) {
            stats.add(new DashboardStat(getString(R.string.today_sales), NumberFormatUtil.formatAmount(summary.getTodaysSales()), R.drawable.ic_dashboard_sales));
        }
        if (summary.getPendingPurchaseOrders() != null) {
            stats.add(new DashboardStat(getString(R.string.pending_purchase_orders), NumberFormatUtil.formatWhole(summary.getPendingPurchaseOrders()), R.drawable.ic_dashboard_pending));
        }
        if (summary.getLowStockItems() != null) {
            stats.add(new DashboardStat(getString(R.string.low_stock), NumberFormatUtil.formatWhole(summary.getLowStockItems()), R.drawable.ic_dashboard_warning));
        }
        if (summary.getActiveWarehouses() != null) {
            stats.add(new DashboardStat(getString(R.string.active_warehouses), NumberFormatUtil.formatWhole(summary.getActiveWarehouses()), R.drawable.ic_dashboard_warehouse));
        }

        for (DashboardStat stat : stats) {
            binding.summaryGrid.addView(createSummaryCard(stat));
        }
    }

    private View createSummaryCard(DashboardStat stat) {
        MaterialCardView cardView = new MaterialCardView(this);
        GridLayout.LayoutParams cardParams = new GridLayout.LayoutParams();
        cardParams.width = 0;
        cardParams.height = GridLayout.LayoutParams.WRAP_CONTENT;
        cardParams.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        cardParams.setMargins(0, 0, 0, getResources().getDimensionPixelSize(R.dimen.spacing_small));
        cardView.setLayoutParams(cardParams);
        cardView.setCardBackgroundColor(getColor(R.color.card_surface));
        cardView.setCardElevation(getResources().getDimension(R.dimen.card_elevation));
        cardView.setRadius(getResources().getDimension(R.dimen.card_corner_radius));
        cardView.setMinimumHeight(getResources().getDimensionPixelSize(R.dimen.summary_card_min_height));

        android.widget.LinearLayout content = new android.widget.LinearLayout(this);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        content.setPadding(
                getResources().getDimensionPixelSize(R.dimen.card_padding),
                getResources().getDimensionPixelSize(R.dimen.card_padding),
                getResources().getDimensionPixelSize(R.dimen.card_padding),
                getResources().getDimensionPixelSize(R.dimen.card_padding)
        );

        ImageView iconView = new ImageView(this);
        iconView.setImageResource(stat.getIconResId());
        iconView.setColorFilter(getColor(R.color.status_text));
        iconView.setContentDescription(null);
        android.widget.LinearLayout.LayoutParams iconParams = new android.widget.LinearLayout.LayoutParams(
                getResources().getDimensionPixelSize(R.dimen.summary_icon_size),
                getResources().getDimensionPixelSize(R.dimen.summary_icon_size)
        );
        content.addView(iconView, iconParams);

        MaterialTextView valueView = new MaterialTextView(this);
        valueView.setTextAppearance(this, com.google.android.material.R.style.TextAppearance_MaterialComponents_Headline5);
        valueView.setTextColor(getColor(R.color.text_primary));
        valueView.setText(stat.getValue());

        MaterialTextView labelView = new MaterialTextView(this);
        labelView.setTextAppearance(this, com.google.android.material.R.style.TextAppearance_MaterialComponents_Body2);
        labelView.setTextColor(getColor(R.color.text_secondary));
        labelView.setText(stat.getLabel());

        content.addView(valueView);
        content.addView(labelView);
        cardView.addView(content);
        return cardView;
    }

    private void bindOptionalSectionState(TextView textView, boolean empty, String error, int emptyTextResId) {
        if (!ValidationUtil.isEmpty(error)) {
            textView.setVisibility(View.VISIBLE);
            textView.setText(error);
        } else if (empty) {
            textView.setVisibility(View.VISIBLE);
            textView.setText(emptyTextResId);
        } else {
            textView.setVisibility(View.GONE);
        }
    }

    private String resolveSaleStatus(RecentSale sale) {
        if (!ValidationUtil.isEmpty(sale.getPaymentStatus())) {
            return sale.getPaymentStatus();
        }
        return sale.getStatus();
    }

    private String display(String value) {
        return ValidationUtil.isEmpty(value) ? getString(R.string.unavailable) : value;
    }

    private <T> List<T> copyPreview(List<T> source) {
        List<T> preview = new ArrayList<>();
        if (source == null || source.isEmpty()) {
            return preview;
        }
        int limit = Math.min(source.size(), DASHBOARD_PREVIEW_LIMIT);
        for (int index = 0; index < limit; index++) {
            preview.add(source.get(index));
        }
        return preview;
    }

    private void showLoadingState(boolean userRefresh) {
        binding.errorContainer.setVisibility(View.GONE);
        if (!hasLoadedContent && !userRefresh) {
            binding.progressDashboard.setVisibility(View.VISIBLE);
            binding.swipeRefresh.setVisibility(View.GONE);
        } else {
            binding.progressDashboard.setVisibility(View.GONE);
            binding.swipeRefresh.setVisibility(View.VISIBLE);
            binding.swipeRefresh.setRefreshing(true);
        }
    }

    private void showContentState() {
        binding.progressDashboard.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
        binding.swipeRefresh.setVisibility(View.VISIBLE);
        binding.swipeRefresh.setRefreshing(false);
    }

    private void handleDashboardError(DashboardError error) {
        binding.swipeRefresh.setRefreshing(false);
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.dashboard_load_failed)
                : error.getMessage();
        if (hasLoadedContent) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            binding.progressDashboard.setVisibility(View.GONE);
            binding.swipeRefresh.setVisibility(View.VISIBLE);
            return;
        }
        binding.progressDashboard.setVisibility(View.GONE);
        binding.swipeRefresh.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.VISIBLE);
        binding.textError.setText(message);
    }

    private void bindOptionalText(TextView textView, String value) {
        if (ValidationUtil.isEmpty(value)) {
            textView.setVisibility(View.GONE);
            return;
        }
        textView.setVisibility(View.VISIBLE);
        textView.setText(value);
    }

    private String formatOptionalLabel(int labelResId, String value) {
        if (ValidationUtil.isEmpty(value)) {
            return "";
        }
        return getString(labelResId, value);
    }

    private void logout() {
        if (dashboardApiService != null) {
            dashboardApiService.cancelRequests();
        }
        sessionManager.clearSession();
        // Server-side logout and token revocation can be added when real auth exists.
        redirectToLogin();
    }

    private void showComingSoon(String moduleName) {
        Toast.makeText(this, getString(R.string.module_coming_soon, moduleName), Toast.LENGTH_SHORT).show();
    }

    private void showMessage(int messageResId) {
        Toast.makeText(this, getString(messageResId), Toast.LENGTH_SHORT).show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
