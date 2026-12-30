package com.smartresto.personal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class RestoMenuAdapter extends RecyclerView.Adapter<RestoMenuAdapter.ViewHolder> {

    public interface OnMenuManageListener {
        void onEditItem(MockRepository.RestoItem item);
        void onDeleteItem(MockRepository.RestoItem item);
        void onToggleStock(MockRepository.RestoItem item, boolean inStock);
    }

    private List<MockRepository.RestoItem> items;
    private final OnMenuManageListener listener;

    public RestoMenuAdapter(List<MockRepository.RestoItem> items, OnMenuManageListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void updateItems(List<MockRepository.RestoItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rest_product_manage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MockRepository.RestoItem item = items.get(position);
        holder.tvName.setText(item.name);
        holder.tvCategory.setText(item.category);
        holder.tvPrice.setText(String.format(Locale.getDefault(), "₹ %.2f", item.price));

        if (item.isVeg) {
            holder.tvDietary.setText("Veg 🟢");
            holder.tvDietary.setTextColor(0xFF15803D);
        } else {
            holder.tvDietary.setText("Non-Veg 🔴");
            holder.tvDietary.setTextColor(0xFFDC2626);
        }

        holder.tvStock.setText(String.format(Locale.getDefault(), "Stock: %.0f | Cost: ₹ %.0f", item.stockQty, item.costPrice));

        holder.switchInStock.setOnCheckedChangeListener(null);
        holder.switchInStock.setChecked(item.inStock);

        holder.switchInStock.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleStock(item, isChecked);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditItem(item);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteItem(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvCategory;
        TextView tvDietary;
        TextView tvName;
        TextView tvPrice;
        TextView tvStock;
        SwitchCompat switchInStock;
        ImageView btnEdit;
        ImageView btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivManageItemPhoto);
            tvCategory = itemView.findViewById(R.id.tvManageItemCategory);
            tvDietary = itemView.findViewById(R.id.tvManageDietary);
            tvName = itemView.findViewById(R.id.tvManageItemName);
            tvPrice = itemView.findViewById(R.id.tvManageItemPrice);
            tvStock = itemView.findViewById(R.id.tvManageItemStock);
            switchInStock = itemView.findViewById(R.id.switchManageInStock);
            btnEdit = itemView.findViewById(R.id.btnEditManageItem);
            btnDelete = itemView.findViewById(R.id.btnDeleteManageItem);
        }
    }
}