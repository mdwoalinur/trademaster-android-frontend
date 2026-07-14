package com.trademaster.mobile.controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trademaster.mobile.R;
import com.trademaster.mobile.adapter.CreateSaleLineAdapter;
import com.trademaster.mobile.databinding.ActivityCreateSaleBinding;
import com.trademaster.mobile.databinding.ItemDetailRowBinding;
import com.trademaster.mobile.model.CreateSaleLine;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.CustomerError;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.model.ProductError;
import com.trademaster.mobile.model.Sale;
import com.trademaster.mobile.model.SaleError;
import com.trademaster.mobile.model.Warehouse;
import com.trademaster.mobile.network.CustomerApiService;
import com.trademaster.mobile.network.ProductApiService;
import com.trademaster.mobile.network.SaleApiService;
import com.trademaster.mobile.session.SessionManager;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CreateSaleActivity extends AppCompatActivity {

    private ActivityCreateSaleBinding binding;
    private SessionManager sessionManager;
    private SaleApiService saleApiService;
    private CustomerApiService customerApiService;
    private ProductApiService productApiService;
    private CreateSaleLineAdapter lineAdapter;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<CreateSaleLine> lines = new ArrayList<>();
    private Customer selectedCustomer;
    private Warehouse selectedWarehouse;
    private int pendingLookupCount;
    private boolean submitting;
    private boolean dirty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        binding = ActivityCreateSaleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        saleApiService = new SaleApiService(this, sessionManager);
        customerApiService = new CustomerApiService(this, sessionManager);
        productApiService = new ProductApiService(this, sessionManager);
        setupToolbar();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmDiscardIfNeeded();
            }
        });
        setupForm();
        updateTotals();
        loadLookups();
    }

    @Override
    protected void onDestroy() {
        if (saleApiService != null) {
            saleApiService.cancelCreateRequests();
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
            getSupportActionBar().setTitle(R.string.create_sale);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(view -> confirmDiscardIfNeeded());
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

    private void setupForm() {
        lineAdapter = new CreateSaleLineAdapter(new CreateSaleLineAdapter.OnLineChangedListener() {
            @Override
            public void onLineChanged() {
                dirty = true;
                updateTotals();
            }

            @Override
            public void onRemoveLine(CreateSaleLine line) {
                lines.remove(line);
                dirty = true;
                lineAdapter.submitList(lines);
                updateTotals();
            }
        });
        binding.recyclerLines.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerLines.setAdapter(lineAdapter);
        binding.buttonSelectCustomer.setOnClickListener(view -> showCustomerDialog());
        binding.buttonSelectWarehouse.setOnClickListener(view -> showWarehouseDialog());
        binding.buttonAddProduct.setOnClickListener(view -> showProductDialog());
        binding.buttonSubmit.setOnClickListener(view -> confirmCreateSale());
    }

    private void loadLookups() {
        showLookupLoading(true);
        pendingLookupCount = 3;
        customerApiService.getCustomers(new CustomerApiService.CustomerListCallback() {
            @Override
            public void onSuccess(List<Customer> nextCustomers) {
                customers.clear();
                if (nextCustomers != null) {
                    customers.addAll(nextCustomers);
                }
                finishLookup();
            }

            @Override
            public void onError(CustomerError error) {
                handleLookupError(error == null ? null : error.getMessage(), error != null && error.isUnauthorized());
                finishLookup();
            }
        });
        productApiService.getProducts(new ProductApiService.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> nextProducts) {
                products.clear();
                if (nextProducts != null) {
                    products.addAll(nextProducts);
                }
                finishLookup();
            }

            @Override
            public void onError(ProductError error) {
                handleLookupError(error == null ? null : error.getMessage(), error != null && error.isUnauthorized());
                finishLookup();
            }
        });
        saleApiService.getWarehouses(new SaleApiService.WarehouseListCallback() {
            @Override
            public void onSuccess(List<Warehouse> nextWarehouses) {
                warehouses.clear();
                if (nextWarehouses != null) {
                    warehouses.addAll(nextWarehouses);
                }
                finishLookup();
            }

            @Override
            public void onError(SaleError error) {
                handleLookupError(error == null ? null : error.getMessage(), error != null && error.isUnauthorized());
                finishLookup();
            }
        });
    }

    private void finishLookup() {
        pendingLookupCount--;
        if (pendingLookupCount <= 0) {
            showLookupLoading(false);
        }
    }

    private void handleLookupError(String message, boolean unauthorized) {
        if (unauthorized) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        if (!ValidationUtil.isEmpty(message)) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void showCustomerDialog() {
        showSearchableDialog(getString(R.string.select_customer), buildCustomerOptions(), position -> {
            selectedCustomer = customers.get(position);
            binding.buttonSelectCustomer.setText(customerLabel(selectedCustomer));
            dirty = true;
        });
    }

    private void showWarehouseDialog() {
        showSearchableDialog(getString(R.string.select_warehouse), buildWarehouseOptions(), position -> {
            selectedWarehouse = warehouses.get(position);
            binding.buttonSelectWarehouse.setText(warehouseLabel(selectedWarehouse));
            dirty = true;
        });
    }

    private void showProductDialog() {
        showSearchableDialog(getString(R.string.add_product), buildProductOptions(), position -> {
            Product product = products.get(position);
            addProduct(product);
        });
    }

    private void showSearchableDialog(String title, List<String> options, SelectionListener listener) {
        if (options.isEmpty()) {
            Toast.makeText(this, R.string.no_lookup_values, Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = getResources().getDimensionPixelSize(R.dimen.screen_padding);
        container.setPadding(padding, padding / 2, padding, 0);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setHint(R.string.search);
        ListView listView = new ListView(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>(options));
        listView.setAdapter(adapter);
        container.addView(input, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        container.addView(listView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, getResources().getDimensionPixelSize(R.dimen.selection_dialog_list_height)));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        final List<Integer> visibleIndexes = new ArrayList<>();
        for (int index = 0; index < options.size(); index++) {
            visibleIndexes.add(index);
        }
        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                visibleIndexes.clear();
                List<String> filtered = new ArrayList<>();
                for (int index = 0; index < options.size(); index++) {
                    String label = options.get(index);
                    if (ValidationUtil.isEmpty(query) || label.toLowerCase(Locale.getDefault()).contains(query)) {
                        visibleIndexes.add(index);
                        filtered.add(label);
                    }
                }
                adapter.clear();
                adapter.addAll(filtered);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < visibleIndexes.size()) {
                listener.onSelected(visibleIndexes.get(position));
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void addProduct(Product product) {
        if (product == null || product.getId() == null) {
            return;
        }
        for (CreateSaleLine line : lines) {
            Product existing = line.getProduct();
            if (existing != null && product.getId().equals(existing.getId())) {
                line.setQuantity(line.getQuantity() + 1);
                dirty = true;
                lineAdapter.submitList(lines);
                updateTotals();
                return;
            }
        }
        lines.add(new CreateSaleLine(product, 1));
        dirty = true;
        lineAdapter.submitList(lines);
        updateTotals();
    }

    private void confirmCreateSale() {
        String validationMessage = validateForm();
        if (!ValidationUtil.isEmpty(validationMessage)) {
            Toast.makeText(this, validationMessage, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.create_sale)
                .setMessage(R.string.create_sale_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.create_sale, (dialog, which) -> submitSale())
                .show();
    }

    private String validateForm() {
        if (selectedCustomer == null || selectedCustomer.getCustomerId() == null) {
            return getString(R.string.customer_required);
        }
        if (selectedWarehouse == null || selectedWarehouse.getId() == null) {
            return getString(R.string.warehouse_required);
        }
        if (lines.isEmpty()) {
            return getString(R.string.sale_items_required);
        }
        for (CreateSaleLine line : lines) {
            if (line.getProduct() == null || line.getProduct().getId() == null) {
                return getString(R.string.invalid_product);
            }
            if (line.getQuantity() <= 0) {
                return getString(R.string.quantity_required);
            }
        }
        return null;
    }

    private void submitSale() {
        if (submitting) {
            return;
        }
        try {
            JSONObject body = buildCreatePayload();
            submitting = true;
            showSubmitting(true);
            saleApiService.createSale(body, new SaleApiService.SaleCallback() {
                @Override
                public void onSuccess(Sale sale) {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    submitting = false;
                    dirty = false;
                    showSubmitting(false);
                    Toast.makeText(CreateSaleActivity.this, R.string.sale_created, Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(CreateSaleActivity.this, SaleDetailsActivity.class);
                    intent.putExtra(SaleDetailsActivity.EXTRA_SALE_ID, sale == null || sale.getSaleId() == null ? -1L : sale.getSaleId());
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onError(SaleError error) {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    submitting = false;
                    showSubmitting(false);
                    handleCreateError(error);
                }
            });
        } catch (JSONException exception) {
            Toast.makeText(this, R.string.sale_create_failed, Toast.LENGTH_LONG).show();
        }
    }

    private JSONObject buildCreatePayload() throws JSONException {
        BigDecimal subtotal = calculateSubtotal();
        JSONObject body = new JSONObject();
        body.put("customerId", selectedCustomer.getCustomerId());
        body.put("warehouseId", selectedWarehouse.getId());
        body.put("subtotal", subtotal.toPlainString());
        body.put("discountAmount", BigDecimal.ZERO.toPlainString());
        body.put("taxAmount", BigDecimal.ZERO.toPlainString());
        body.put("totalAmount", subtotal.toPlainString());
        body.put("paidAmount", BigDecimal.ZERO.toPlainString());
        String notes = binding.inputNotes.getText() == null ? null : binding.inputNotes.getText().toString().trim();
        if (!ValidationUtil.isEmpty(notes)) {
            body.put("notes", notes);
        }
        JSONArray items = new JSONArray();
        for (CreateSaleLine line : lines) {
            JSONObject item = new JSONObject();
            item.put("productId", line.getProduct().getId());
            item.put("quantity", line.getQuantity());
            item.put("unitPrice", line.getUnitPrice().toPlainString());
            item.put("discountPercent", BigDecimal.ZERO.toPlainString());
            item.put("discountAmount", BigDecimal.ZERO.toPlainString());
            item.put("taxRate", BigDecimal.ZERO.toPlainString());
            item.put("totalPrice", line.getTotalPrice().toPlainString());
            items.put(item);
        }
        body.put("items", items);
        return body;
    }

    private void handleCreateError(SaleError error) {
        if (error != null && error.isUnauthorized()) {
            Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
            sessionManager.clearSession();
            redirectToLogin();
            return;
        }
        String message = error == null || ValidationUtil.isEmpty(error.getMessage())
                ? getString(R.string.sale_create_failed)
                : error.getMessage();
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void updateTotals() {
        binding.listTotals.removeAllViews();
        BigDecimal subtotal = calculateSubtotal();
        addRow(R.string.subtotal, NumberFormatUtil.formatAmount(subtotal));
        addRow(R.string.discount_amount, NumberFormatUtil.formatAmount(BigDecimal.ZERO));
        addRow(R.string.tax_amount, NumberFormatUtil.formatAmount(BigDecimal.ZERO));
        addRow(R.string.paid_amount, NumberFormatUtil.formatAmount(BigDecimal.ZERO));
        addRow(R.string.due_amount, NumberFormatUtil.formatAmount(subtotal));
        addRow(R.string.total_amount, NumberFormatUtil.formatAmount(subtotal));
    }

    private BigDecimal calculateSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CreateSaleLine line : lines) {
            if (line.getQuantity() > 0) {
                subtotal = subtotal.add(line.getTotalPrice());
            }
        }
        return subtotal;
    }

    private void addRow(int labelResId, String value) {
        ItemDetailRowBinding rowBinding = ItemDetailRowBinding.inflate(getLayoutInflater(), binding.listTotals, false);
        rowBinding.textLabel.setText(labelResId);
        rowBinding.textValue.setText(value);
        binding.listTotals.addView(rowBinding.getRoot());
    }

    private List<String> buildCustomerOptions() {
        List<String> options = new ArrayList<>();
        for (Customer customer : customers) {
            options.add(customerLabel(customer));
        }
        return options;
    }

    private List<String> buildWarehouseOptions() {
        List<String> options = new ArrayList<>();
        for (Warehouse warehouse : warehouses) {
            options.add(warehouseLabel(warehouse));
        }
        return options;
    }

    private List<String> buildProductOptions() {
        List<String> options = new ArrayList<>();
        for (Product product : products) {
            String name = product == null || ValidationUtil.isEmpty(product.getProductName())
                    ? getString(R.string.unknown_product)
                    : product.getProductName();
            String code = product == null || ValidationUtil.isEmpty(product.getProductCode())
                    ? getString(R.string.unavailable)
                    : product.getProductCode();
            options.add(getString(R.string.lookup_label_format, name, code));
        }
        return options;
    }

    private String customerLabel(Customer customer) {
        if (customer == null) {
            return getString(R.string.unknown_customer);
        }
        String name = ValidationUtil.isEmpty(customer.getCustomerName()) ? getString(R.string.unknown_customer) : customer.getCustomerName();
        String code = ValidationUtil.isEmpty(customer.getCustomerCode()) ? getString(R.string.unavailable) : customer.getCustomerCode();
        return getString(R.string.lookup_label_format, name, code);
    }

    private String warehouseLabel(Warehouse warehouse) {
        if (warehouse == null) {
            return getString(R.string.unknown_warehouse);
        }
        String name = ValidationUtil.isEmpty(warehouse.getName()) ? getString(R.string.unknown_warehouse) : warehouse.getName();
        String code = ValidationUtil.isEmpty(warehouse.getWarehouseCode()) ? getString(R.string.unavailable) : warehouse.getWarehouseCode();
        return getString(R.string.lookup_label_format, name, code);
    }

    private void showLookupLoading(boolean visible) {
        binding.progressCreateSale.setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.contentScroll.setVisibility(visible ? View.GONE : View.VISIBLE);
    }

    private void showSubmitting(boolean visible) {
        binding.progressCreateSale.setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.buttonSubmit.setEnabled(!visible);
        binding.buttonSelectCustomer.setEnabled(!visible);
        binding.buttonSelectWarehouse.setEnabled(!visible);
        binding.buttonAddProduct.setEnabled(!visible);
    }

    private void confirmDiscardIfNeeded() {
        if (!dirty || submitting) {
            finish();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.discard_sale)
                .setMessage(R.string.discard_sale_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.discard, (dialog, which) -> finish())
                .show();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private interface SelectionListener {
        void onSelected(int position);
    }
}
