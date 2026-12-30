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
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.ViewHolder> {

    public interface OnRoomClickListener {
        void onRoomClick(RoomRepository.RoomItem room);
        void onRoomLongClick(RoomRepository.RoomItem room);
    }

    private List<RoomRepository.RoomItem> rooms;
    private final OnRoomClickListener listener;

    public RoomAdapter(List<RoomRepository.RoomItem> rooms, OnRoomClickListener listener) {
        this.rooms = rooms;
        this.listener = listener;
    }

    public void updateRooms(List<RoomRepository.RoomItem> newRooms) {
        this.rooms = newRooms;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RoomRepository.RoomItem room = rooms.get(position);

        holder.tvRoomNumber.setText(room.roomNumber);
        holder.tvRoomType.setText(room.roomType);
        holder.tvRoomPrice.setText(String.format(Locale.getDefault(), "₹ %.0f / day", room.pricePerNight));

        String st = room.status != null ? room.status.toUpperCase(Locale.ROOT) : "AVAILABLE";

        if ("OCCUPIED".equals(st)) {
            holder.llRoomStatusBg.setBackgroundColor(Color.parseColor("#D32F2F"));
            holder.tvGuestName.setVisibility(View.VISIBLE);
            holder.tvGuestName.setText(room.guestName != null && !room.guestName.isEmpty() ? room.guestName : "Occupied");
        } else if ("RESERVED".equals(st)) {
            holder.llRoomStatusBg.setBackgroundColor(Color.parseColor("#F59E0B"));
            holder.tvGuestName.setVisibility(View.VISIBLE);
            holder.tvGuestName.setText(room.guestName != null && !room.guestName.isEmpty() ? room.guestName : "Reserved");
        } else if ("CLEANING".equals(st)) {
            holder.llRoomStatusBg.setBackgroundColor(Color.parseColor("#1976D2"));
            holder.tvGuestName.setVisibility(View.GONE);
        } else {
            holder.llRoomStatusBg.setBackgroundColor(Color.parseColor("#388E3C"));
            holder.tvGuestName.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onRoomLongClick(room);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return rooms != null ? rooms.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout llRoomStatusBg;
        TextView tvRoomNumber;
        TextView tvRoomType;
        TextView tvRoomPrice;
        TextView tvGuestName;

        ViewHolder(View itemView) {
            super(itemView);
            llRoomStatusBg = itemView.findViewById(R.id.llRoomStatusBg);
            tvRoomNumber = itemView.findViewById(R.id.tvRoomNumber);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            tvRoomPrice = itemView.findViewById(R.id.tvRoomPrice);
            tvGuestName = itemView.findViewById(R.id.tvGuestName);
        }
    }
}