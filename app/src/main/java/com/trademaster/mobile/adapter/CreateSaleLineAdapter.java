package com.trademaster.mobile.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ItemCreateSaleLineBinding;
import com.trademaster.mobile.model.CreateSaleLine;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class CreateSaleLineAdapter extends RecyclerView.Adapter<CreateSaleLineAdapter.LineViewHolder> {

    private final List<CreateSaleLine> lines = new ArrayList<>();
    private final OnLineChangedListener listener;

    public CreateSaleLineAdapter(OnLineChangedListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CreateSaleLine> nextLines) {
        lines.clear();
        if (nextLines != null) {
            lines.addAll(nextLines);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCreateSaleLineBinding binding = ItemCreateSaleLineBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new LineViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LineViewHolder holder, int position) {
        holder.bind(lines.get(position));
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    class LineViewHolder extends RecyclerView.ViewHolder {
        private final ItemCreateSaleLineBinding binding;
        private TextWatcher quantityWatcher;

        LineViewHolder(ItemCreateSaleLineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CreateSaleLine line) {
            if (quantityWatcher != null) {
                binding.inputQuantity.removeTextChangedListener(quantityWatcher);
            }
            Product product = line == null ? null : line.getProduct();
            binding.textProduct.setText(product == null || ValidationUtil.isEmpty(product.getProductName())
                    ? binding.getRoot().getContext().getString(R.string.unknown_product)
                    : product.getProductName());
            binding.textCode.setText(product == null || ValidationUtil.isEmpty(product.getProductCode())
                    ? binding.getRoot().getContext().getString(R.string.unavailable)
                    : product.getProductCode());
            binding.textUnitPrice.setText(NumberFormatUtil.formatAmount(line == null ? null : line.getUnitPrice()));
            binding.textLineTotal.setText(NumberFormatUtil.formatAmount(line == null ? null : line.getTotalPrice()));
            binding.inputQuantity.setText(String.valueOf(line == null ? 1 : line.getQuantity()));
            quantityWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    int quantity = 0;
                    try {
                        quantity = Integer.parseInt(s == null ? "" : s.toString());
                    } catch (NumberFormatException ignored) {
                    }
                    if (line != null) {
                        line.setQuantity(quantity);
                    }
                    binding.textLineTotal.setText(NumberFormatUtil.formatAmount(line == null ? null : line.getTotalPrice()));
                    if (listener != null) {
                        listener.onLineChanged();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            };
            binding.inputQuantity.addTextChangedListener(quantityWatcher);
            binding.buttonRemove.setOnClickListener(view -> {
                if (listener != null && line != null) {
                    listener.onRemoveLine(line);
                }
            });
        }
    }

    public interface OnLineChangedListener {
        void onLineChanged();

        void onRemoveLine(CreateSaleLine line);
    }
}
