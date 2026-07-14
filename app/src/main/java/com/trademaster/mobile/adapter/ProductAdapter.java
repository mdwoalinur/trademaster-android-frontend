package com.trademaster.mobile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ItemProductBinding;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.util.ImageUrlUtil;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.StatusFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Product> newProducts) {
        products.clear();
        if (newProducts != null) {
            products.addAll(newProducts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(products.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        private final ItemProductBinding binding;

        ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Product product, OnProductClickListener listener) {
            binding.textProductName.setText(display(product.getProductName(), itemView.getContext().getString(R.string.unknown_product)));
            binding.textProductCode.setText(display(firstNotBlank(product.getProductCode(), product.getSku()), itemView.getContext().getString(R.string.unavailable)));
            binding.textSellingPrice.setText(display(NumberFormatUtil.formatAmount(product.getSellingPrice()), itemView.getContext().getString(R.string.unavailable)));
            binding.textUnit.setText(display(product.getSelectUnit(), itemView.getContext().getString(R.string.unavailable)));
            binding.textStatus.setText(StatusFormatUtil.format(product.getStatus()));
            binding.textReorderLevel.setText(product.getReorderLevel() == null
                    ? itemView.getContext().getString(R.string.unavailable)
                    : itemView.getContext().getString(R.string.product_reorder_format, NumberFormatUtil.formatQuantity(product.getReorderLevel())));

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

            binding.getRoot().setOnClickListener(view -> {
                if (listener != null && product.getId() != null) {
                    listener.onProductClick(product.getId());
                }
            });
        }

        private String firstNotBlank(String first, String second) {
            return ValidationUtil.isEmpty(first) ? second : first;
        }

        private String display(String value, String fallback) {
            return ValidationUtil.isEmpty(value) ? fallback : value;
        }
    }

    public interface OnProductClickListener {
        void onProductClick(long productId);
    }
}
