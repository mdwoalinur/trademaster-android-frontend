package com.trademaster.mobile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ItemSaleBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.model.Sale;
import com.trademaster.mobile.util.DateTimeFormatUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    private final List<Sale> sales = new ArrayList<>();
    private final Map<Long, Customer> customerMap = new HashMap<>();
    private final OnSaleClickListener listener;

    public SaleAdapter(OnSaleClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Sale> nextSales, Map<Long, Customer> customers) {
        sales.clear();
        if (nextSales != null) {
            sales.addAll(nextSales);
        }
        customerMap.clear();
        if (customers != null) {
            customerMap.putAll(customers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSaleBinding binding = ItemSaleBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SaleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        holder.bind(sales.get(position));
    }

    @Override
    public int getItemCount() {
        return sales.size();
    }

    class SaleViewHolder extends RecyclerView.ViewHolder {
        private final ItemSaleBinding binding;

        SaleViewHolder(ItemSaleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Sale sale) {
            Long saleId = sale == null ? null : sale.getSaleId();
            binding.textInvoice.setText(display(sale == null ? null : sale.getInvoiceNo(), binding.getRoot().getContext().getString(R.string.unknown_sale)));
            binding.textCustomer.setText(resolveCustomerName(sale == null ? null : sale.getCustomerId()));
            binding.textDate.setText(DateTimeFormatUtil.formatBackendDateTime(sale == null ? null : sale.getSaleDate()));
            binding.textTotal.setText(NumberFormatUtil.formatAmount(sale == null ? null : sale.getTotalAmount()));
            binding.textDue.setText(binding.getRoot().getContext().getString(R.string.sale_due_format,
                    NumberFormatUtil.formatAmount(sale == null ? null : sale.getDueAmount())));
            binding.textStatus.setText(StatusFormatUtil.format(sale == null ? null : sale.getStatus()));
            binding.textPaymentStatus.setText(StatusFormatUtil.format(sale == null ? null : sale.getPaymentStatus()));
            binding.getRoot().setOnClickListener(view -> {
                if (listener != null && saleId != null && saleId > 0L) {
                    listener.onSaleClick(saleId);
                }
            });
        }

        private String resolveCustomerName(Long customerId) {
            if (customerId == null) {
                return binding.getRoot().getContext().getString(R.string.unavailable);
            }
            Customer customer = customerMap.get(customerId);
            if (customer != null && !ValidationUtil.isEmpty(customer.getCustomerName())) {
                return customer.getCustomerName();
            }
            return binding.getRoot().getContext().getString(R.string.customer_id_format, String.valueOf(customerId));
        }

        private String display(String value, String fallback) {
            return ValidationUtil.isEmpty(value) ? fallback : value;
        }
    }

    public interface OnSaleClickListener {
        void onSaleClick(long saleId);
    }
}
