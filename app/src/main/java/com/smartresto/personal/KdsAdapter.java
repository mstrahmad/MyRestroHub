package com.smartresto.personal;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

public class KdsAdapter extends RecyclerView.Adapter<KdsAdapter.ViewHolder> {

    public interface OnKdsActionListener {
        void onActionClick(OrderRepository.PosOrder order);
    }

    private List<OrderRepository.PosOrder> orders;
    private final OnKdsActionListener actionListener;

    public KdsAdapter(List<OrderRepository.PosOrder> orders, OnKdsActionListener actionListener) {
        this.orders = orders;
        this.actionListener = actionListener;
    }

    public void updateOrders(List<OrderRepository.PosOrder> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kds_order_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderRepository.PosOrder order = orders.get(position);

        holder.tvKdsTable.setText(order.tableKey);
        holder.tvKdsKot.setText(order.kotNo);
        holder.tvKdsTypeBadge.setText(order.orderType.replace("_", " "));
        holder.tvKdsWaiter.setText(order.serverName != null ? order.serverName : "Server: Staff");

        // Calculate elapsed time
        long elapsedSec = (System.currentTimeMillis() - order.createdAtMs) / 1000;
        long mins = elapsedSec / 60;
        long secs = elapsedSec % 60;
        holder.tvKdsTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));

        // Format status badge & action button
        String status = order.status != null ? order.status.toUpperCase(Locale.ROOT) : "NEW";
        holder.tvKdsStatusBadge.setText(status);

        if ("NEW".equals(status)) {
            holder.cardKdsTicket.setStrokeColor(Color.parseColor("#F59E0B"));
            holder.tvKdsStatusBadge.setText("NEW");
            holder.tvKdsStatusBadge.setTextColor(Color.parseColor("#B45309"));
            holder.tvKdsStatusBadge.setBackgroundColor(Color.parseColor("#FEF3C7"));

            holder.btnKdsAction.setText("Start Cooking");
            holder.btnKdsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2563EB")));
        } else if ("COOKING".equals(status) || "PREPARING".equals(status)) {
            holder.cardKdsTicket.setStrokeColor(Color.parseColor("#1D4ED8"));
            holder.tvKdsStatusBadge.setText("COOKING");
            holder.tvKdsStatusBadge.setTextColor(Color.parseColor("#1D4ED8"));
            holder.tvKdsStatusBadge.setBackgroundColor(Color.parseColor("#EFF6FF"));

            holder.btnKdsAction.setText("Mark Ready");
            holder.btnKdsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#16A34A")));
        } else if ("READY".equals(status)) {
            holder.cardKdsTicket.setStrokeColor(Color.parseColor("#16A34A"));
            holder.tvKdsStatusBadge.setText("READY");
            holder.tvKdsStatusBadge.setTextColor(Color.parseColor("#15803D"));
            holder.tvKdsStatusBadge.setBackgroundColor(Color.parseColor("#F0FDF4"));

            holder.btnKdsAction.setText("Complete Order");
            holder.btnKdsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F172A")));
        } else {
            holder.cardKdsTicket.setStrokeColor(Color.parseColor("#64748B"));
            holder.tvKdsStatusBadge.setText("COMPLETED");
            holder.tvKdsStatusBadge.setTextColor(Color.parseColor("#475569"));
            holder.tvKdsStatusBadge.setBackgroundColor(Color.parseColor("#F1F5F9"));

            holder.btnKdsAction.setText("Order Done");
            holder.btnKdsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#64748B")));
        }

        // Render ordered items
        holder.llKdsItems.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(holder.itemView.getContext());
        if (order.items != null) {
            for (OrderRepository.OrderItem item : order.items) {
                TextView itemTextView = new TextView(holder.itemView.getContext());
                String itemText = String.format(Locale.getDefault(), "• %dx  %s", item.quantity, item.name);
                if (item.note != null && !item.note.isEmpty()) {
                    itemText += " (" + item.note + ")";
                }
                itemTextView.setText(itemText);
                itemTextView.setTextSize(14f);
                itemTextView.setTextColor(Color.parseColor("#1E293B"));
                itemTextView.setPadding(0, 4, 0, 4);
                holder.llKdsItems.addView(itemTextView);
            }
        }

        holder.btnKdsAction.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onActionClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardKdsTicket;
        TextView tvKdsTable;
        TextView tvKdsKot;
        TextView tvKdsTypeBadge;
        TextView tvKdsTimer;
        TextView tvKdsStatusBadge;
        TextView tvKdsWaiter;
        LinearLayout llKdsItems;
        MaterialButton btnKdsAction;

        ViewHolder(View itemView) {
            super(itemView);
            cardKdsTicket = itemView.findViewById(R.id.cardKdsTicket);
            tvKdsTable = itemView.findViewById(R.id.tvKdsTable);
            tvKdsKot = itemView.findViewById(R.id.tvKdsKot);
            tvKdsTypeBadge = itemView.findViewById(R.id.tvKdsTypeBadge);
            tvKdsTimer = itemView.findViewById(R.id.tvKdsTimer);
            tvKdsStatusBadge = itemView.findViewById(R.id.tvKdsStatusBadge);
            tvKdsWaiter = itemView.findViewById(R.id.tvKdsWaiter);
            llKdsItems = itemView.findViewById(R.id.llKdsItems);
            btnKdsAction = itemView.findViewById(R.id.btnKdsAction);
        }
    }
}