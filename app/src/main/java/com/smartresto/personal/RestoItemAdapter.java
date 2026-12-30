package com.smartresto.personal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RestoItemAdapter extends RecyclerView.Adapter<RestoItemAdapter.ViewHolder> {

    public interface OnItemQuantityChangeListener {
        void onItemClick(MockRepository.RestoItem item);
        void onIncreaseQty(MockRepository.RestoItem item);
        void onDecreaseQty(MockRepository.RestoItem item);
    }

    private List<MockRepository.RestoItem> items;
    private final Map<String, Integer> cartQuantities; // itemId -> quantity
    private final OnItemQuantityChangeListener listener;

    public RestoItemAdapter(List<MockRepository.RestoItem> items, Map<String, Integer> cartQuantities, OnItemQuantityChangeListener listener) {
        this.items = items;
        this.cartQuantities = cartQuantities;
        this.listener = listener;
    }

    public void updateItems(List<MockRepository.RestoItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rest_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MockRepository.RestoItem item = items.get(position);
        holder.tvProductName.setText(item.name);
        holder.tvProductPrice.setText(String.format(Locale.getDefault(), "₹ %.0f", item.price));

        Integer qtyVal = cartQuantities != null ? cartQuantities.get(item.id) : null;
        int qty = qtyVal != null ? qtyVal : 0;
        if (qty > 0) {
            holder.cardQuantityBadge.setVisibility(View.VISIBLE);
            holder.tvQuantityBadge.setText(String.valueOf(qty));
        } else {
            holder.cardQuantityBadge.setVisibility(View.GONE);
        }

        holder.cardProductRoot.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });

        holder.btnQtyPlus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onIncreaseQty(item);
            }
        });

        holder.btnQtyMinus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDecreaseQty(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardProductRoot;
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvProductPrice;
        CardView cardQuantityBadge;
        TextView tvQuantityBadge;
        TextView btnQtyMinus;
        TextView btnQtyPlus;

        ViewHolder(View itemView) {
            super(itemView);
            cardProductRoot = itemView.findViewById(R.id.cardProductRoot);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            cardQuantityBadge = itemView.findViewById(R.id.cardQuantityBadge);
            tvQuantityBadge = itemView.findViewById(R.id.tvQuantityBadge);
            btnQtyMinus = itemView.findViewById(R.id.btnQtyMinus);
            btnQtyPlus = itemView.findViewById(R.id.btnQtyPlus);
        }
    }
}