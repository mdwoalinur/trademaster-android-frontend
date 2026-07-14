package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trademaster.mobile.R;
import com.trademaster.mobile.adapter.SaleItemAdapter;
import com.trademaster.mobile.databinding.ActivitySaleDetailsBinding;
import com.trademaster.mobile.databinding.ItemDetailRowBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.model.Sale;
import com.trademaster.mobile.model.SaleError;
import com.trademaster.mobile.model.SaleItem;
import com.trademaster.mobile.model.Warehouse;
import com.trademaster.mobile.network.CustomerApiService;
import com.trademaster.mobile.network.ProductApiService;
import com.trademaster.mobile.network.SaleApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.DateTimeFormatUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaleDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_SALE_ID = "extra_sale_id";

    private ActivitySaleDetailsBinding binding;
    private SessionManager sessionManager;
    private SaleApiService saleApiService;
    private CustomerApiService customerApiService;
    private ProductApiService productApiService;
    private SaleItemAdapter itemAdapter;
    private final Map<Long, Customer> customerMap = new HashMap<>();
    private final Map<Long, Product> productMap = new HashMap<>();
    private final Map<Long, Warehouse> warehouseMap = new HashMap<>();
    private long saleId = -1L;
    private boolean loading;
    private Sale loadedSale;
    private List<SaleItem> loadedItems;
    private int pendingLookupCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivitySaleDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        saleApiService = new SaleApiService(this, sessionManager);
        customerApiService = new CustomerApiService(this, sessionManager);
        productApiService = new ProductApiService(this, sessionManager);
        setupToolbar();
        setupList();
        saleId = getIntent().getLongExtra(EXTRA_SALE_ID, -1L);
        binding.buttonRetry.setOnClickListener(view -> loadSale());
        if (saleId <= 0L) {
            showError(getString(R.string.invalid_sale));
        } else {
            loadSale();
        }
    }

    @Override
    protected void onDestroy() {
        if (saleApiService != null) {
            saleApiService.cancelDetailsRequests();
        }
        if (customerApiService != null) {
            customerApiService.cancelListRequests();
        }
        if (productApiService != null) {
            productApiService.cancelListRequests();
        }
        super.onDestroy();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.sale_details);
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
        itemAdapter = new SaleItemAdapter();
        binding.recyclerItems.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerItems.setAdapter(itemAdapter);
    }

    private void loadSale() {
        if (loading) {
            return;
        }
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loading = true;
        showLoading();
        saleApiService.cancelDetailsRequests();
        loadedSale = null;
        loadedItems = null;
        saleApiService.getSaleById(saleId, new SaleApiService.SaleCallback() {
            @Override
            public void onSuccess(Sale sale) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loadedSale = sale;
                loadItems();
            }

            @Override
            public void onError(SaleError error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                handleSaleError(error);
            }
        });
    }

    private void loadItems() {
        saleApiService.getSaleItems(saleId, new SaleApiService.SaleItemsCallback() {
            @Override
            public void onSuccess(List<SaleItem> items) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loadedItems = items;
                loadLookups();
            }

            @Override
            public void onError(SaleError error) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                loading = false;
                handleSaleError(error);
            }
        });
    }

    private void loadLookups() {
        pendingLookupCount = 3;
        customerMap.clear();
        productMap.clear();
        warehouseMap.clear();
        customerApiService.getCustomers(new CustomerApiService.CustomerListCallback() {
            @Override
            public void onSuccess(List<Customer> customers) {
                if (customers != null) {
                    for (Customer customer : customers) {
                        if (customer.getCustomerId() != null) {
                            customerMap.put(customer.getCustomerId(), customer);
                        }
                    }
                }
                finishLookup();
            }

            @Override
            public void onError(com.trademaster.mobile.model.CustomerError error) {
                finishLookup();
            }
        });
        productApiService.getProducts(new ProductApiService.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                if (products != null) {
                    for (Product product : products) {
                        if (product.getId() != null) {
                            productMap.put(product.getId(), product);
                        }
                    }
                }
                finishLookup();
            }

            @Override
            public void onError(com.trademaster.mobile.model.ProductError error) {
                finishLookup();
            }
        });
        saleApiService.getWarehouses(new SaleApiService.WarehouseListCallback() {
            @Override
            public void onSuccess(List<Warehouse> warehouses) {
                if (warehouses != null) {
                    for (Warehouse warehouse : warehouses) {
                        if (warehouse.getId() != null) {
                            warehouseMap.put(warehouse.getId(), warehouse);
                        }
                    }
                }
                finishLookup();
            }

            @Override
            public void onError(SaleError error) {
                finishLookup();
            }
        });
    }

    private void finishLookup() {
        pendingLookupCount--;
        if (pendingLookupCount > 0 || isFinishing() || isDestroyed()) {
            return;
        }
        loading = false;
        bindSale();
        showContent();
    }

    private void bindSale() {
        Sale sale = loadedSale;
        binding.textInvoice.setText(display(sale == null ? null : sale.getInvoiceNo(), getString(R.string.unknown_sale)));
        binding.textStatus.setText(StatusFormatUtil.format(sale == null ? null : sale.getStatus()));
        binding.textPaymentStatus.setText(StatusFormatUtil.format(sale == null ? null : sale.getPaymentStatus()));

        binding.listSaleInfo.removeAllViews();
        binding.listTotals.removeAllViews();
        addRow(binding.listSaleInfo, R.string.customer, resolveCustomerName(sale == null ? null : sale.getCustomerId()));
        addRow(binding.listSaleInfo, R.string.warehouse, resolveWarehouseName(sale == null ? null : sale.getWarehouseId()));
        addRow(binding.listSaleInfo, R.string.invoice_no, sale == null ? null : sale.getInvoiceNo());
        addRow(binding.listSaleInfo, R.string.sale_date, DateTimeFormatUtil.formatBackendDateTime(sale == null ? null : sale.getSaleDate()));
        addRow(binding.listSaleInfo, R.string.created_at, DateTimeFormatUtil.formatBackendDateTime(sale == null ? null : sale.getCreatedAt()));
        addRow(binding.listTotals, R.string.subtotal, NumberFormatUtil.formatAmount(sale == null ? null : sale.getSubtotal()));
        addRow(binding.listTotals, R.string.discount_amount, NumberFormatUtil.formatAmount(sale == null ? null : sale.getDiscountAmount()));
        addRow(binding.listTotals, R.string.tax_amount, NumberFormatUtil.formatAmount(sale == null ? null : sale.getTaxAmount()));
        addRow(binding.listTotals, R.string.total_amount, NumberFormatUtil.formatAmount(sale == null ? null : sale.getTotalAmount()));
        addRow(binding.listTotals, R.string.paid_amount, NumberFormatUtil.formatAmount(sale == null ? null : sale.getPaidAmount()));
        addRow(binding.listTotals, R.string.due_amount, NumberFormatUtil.formatAmount(sale == null ? null : sale.getDueAmount()));
        itemAdapter.submitList(loadedItems, productMap);
        if (sale == null || ValidationUtil.isEmpty(sale.getNotes())) {
            binding.notesCard.setVisibility(View.GONE);
        } else {
            binding.notesCard.setVisibility(View.VISIBLE);
            binding.textNotes.setText(sale.getNotes());
        }
    }

    private String resolveCustomerName(Long customerId) {
        if (customerId == null) {
            return null;
        }
        Customer customer = customerMap.get(customerId);
        if (customer != null && !ValidationUtil.isEmpty(customer.getCustomerName())) {
            return customer.getCustomerName();
        }
        return getString(R.string.customer_id_format, String.valueOf(customerId));
    }

    private String resolveWarehouseName(Long warehouseId) {
        if (warehouseId == null) {
            return null;
        }
        Warehouse warehouse = warehouseMap.get(warehouseId);
        if (warehouse != null && !ValidationUtil.isEmpty(warehouse.getName())) {
            return warehouse.getName();
        }
        return getString(R.string.warehouse_id_format, String.valueOf(warehouseId));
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
        binding.progressSale.setVisibility(View.VISIBLE);
        binding.contentScroll.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
    }

    private void showContent() {
        binding.progressSale.setVisibility(View.GONE);
        binding.errorContainer.setVisibility(View.GONE);
        binding.contentScroll.setVisibility(View.VISIBLE);
    }

    private void handleSaleError(SaleError error) {
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.sale_details_load_failed)
                : error.getMessage();
        showError(message);
    }

    private void showError(String message) {
        binding.progressSale.setVisibility(View.GONE);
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
