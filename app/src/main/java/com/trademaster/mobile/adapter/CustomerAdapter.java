package com.trademaster.mobile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ItemCustomerBinding;
import com.trademaster.mobile.model.Customer;
import com.trademaster.mobile.util.ImageUrlUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private final List<Customer> customers = new ArrayList<>();
    private final OnCustomerClickListener listener;

    public CustomerAdapter(OnCustomerClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Customer> newCustomers) {
        customers.clear();
        if (newCustomers != null) {
            customers.addAll(newCustomers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomerBinding binding = ItemCustomerBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new CustomerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        holder.bind(customers.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return customers.size();
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {

        private final ItemCustomerBinding binding;

        CustomerViewHolder(ItemCustomerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Customer customer, OnCustomerClickListener listener) {
            binding.textCustomerName.setText(display(customer.getCustomerName(), itemView.getContext().getString(R.string.unknown_customer)));
            binding.textCustomerCode.setText(display(customer.getCustomerCode(), itemView.getContext().getString(R.string.unavailable)));
            binding.textCustomerType.setText(StatusFormatUtil.format(customer.getCustomerType()));
            binding.textStatus.setText(formatStatus(customer.getStatus()));
            binding.textContact.setText(display(firstNotBlank(customer.getPhone(), customer.getMobile(), customer.getEmail()), itemView.getContext().getString(R.string.unavailable)));
            binding.textBalance.setText(customer.getCurrentBalance() == null
                    ? itemView.getContext().getString(R.string.unavailable)
                    : itemView.getContext().getString(R.string.customer_balance_format, NumberFormatUtil.formatAmount(customer.getCurrentBalance())));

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

            binding.getRoot().setOnClickListener(view -> {
                if (listener != null && customer.getCustomerId() != null) {
                    listener.onCustomerClick(customer.getCustomerId());
                }
            });
        }

        private String firstNotBlank(String first, String second, String third) {
            if (!ValidationUtil.isEmpty(first)) {
                return first;
            }
            if (!ValidationUtil.isEmpty(second)) {
                return second;
            }
            return third;
        }

        private String display(String value, String fallback) {
            return ValidationUtil.isEmpty(value) ? fallback : value;
        }

        private String formatStatus(Boolean status) {
            if (status == null) {
                return itemView.getContext().getString(R.string.unavailable);
            }
            return itemView.getContext().getString(status ? R.string.active : R.string.inactive);
        }
    }

    public interface OnCustomerClickListener {
        void onCustomerClick(long customerId);
    }
}
