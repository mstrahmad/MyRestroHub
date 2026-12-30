package com.smartresto.personal;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(MockRepository.RestoCategory category, int position);
    }

    private final List<MockRepository.RestoCategory> categories;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0;

    public CategoryAdapter(List<MockRepository.RestoCategory> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rest_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MockRepository.RestoCategory category = categories.get(position);
        holder.tvCategoryName.setText(category.name);

        if (position == selectedPosition) {
            holder.llCategoryRoot.setBackgroundResource(R.drawable.bg_pos_section_header);
            holder.tvCategoryName.setTextColor(Color.parseColor("#0F5FB8"));
        } else {
            holder.llCategoryRoot.setBackgroundColor(Color.TRANSPARENT);
            holder.tvCategoryName.setTextColor(Color.parseColor("#424242"));
        }

        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onCategoryClick(category, selectedPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout llCategoryRoot;
        TextView tvCategoryName;

        ViewHolder(View itemView) {
            super(itemView);
            llCategoryRoot = itemView.findViewById(R.id.llCategoryRoot);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
        }
    }
}