package com.trademaster.mobile.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trademaster.mobile.R;
import com.trademaster.mobile.databinding.ItemSaleDetailProductBinding;
import com.trademaster.mobile.model.Product;
import com.trademaster.mobile.model.SaleItem;
import com.trademaster.mobile.util.NumberFormatUtil;
import com.trademaster.mobile.util.ValidationUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaleItemAdapter extends RecyclerView.Adapter<SaleItemAdapter.SaleItemViewHolder> {

    private final List<SaleItem> items = new ArrayList<>();
    private final Map<Long, Product> productMap = new HashMap<>();

    public void submitList(List<SaleItem> nextItems, Map<Long, Product> products) {
        items.clear();
        if (nextItems != null) {
            items.addAll(nextItems);
        }
        productMap.clear();
        if (products != null) {
            productMap.putAll(products);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SaleItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSaleDetailProductBinding binding = ItemSaleDetailProductBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SaleItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class SaleItemViewHolder extends RecyclerView.ViewHolder {
        private final ItemSaleDetailProductBinding binding;

        SaleItemViewHolder(ItemSaleDetailProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SaleItem item) {
            binding.textProduct.setText(resolveProductName(item == null ? null : item.getProductId()));
            binding.textQuantity.setText(binding.getRoot().getContext().getString(R.string.sale_quantity_format,
                    NumberFormatUtil.formatQuantity(item == null ? null : item.getQuantity())));
            binding.textUnitPrice.setText(NumberFormatUtil.formatAmount(item == null ? null : item.getUnitPrice()));
            binding.textLineTotal.setText(NumberFormatUtil.formatAmount(item == null ? null : item.getTotalPrice()));
        }

        private String resolveProductName(Long productId) {
            if (productId == null) {
                return binding.getRoot().getContext().getString(R.string.unavailable);
            }
            Product product = productMap.get(productId);
            if (product != null && !ValidationUtil.isEmpty(product.getProductName())) {
                return product.getProductName();
            }
            return binding.getRoot().getContext().getString(R.string.product_id_format, String.valueOf(productId));
        }
    }
}
