package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

public class RoomHistoryActivity extends AppCompatActivity implements RoomRepository.OnRoomChangeListener {

    private ImageButton btnBackHistory;
    private LinearLayout llRoomHistoryContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_history);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupListeners();

        RoomRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        RoomRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onRoomsChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        btnBackHistory = findViewById(R.id.btnBackHistory);
        llRoomHistoryContainer = findViewById(R.id.llRoomHistoryContainer);
    }

    private void setupListeners() {
        if (btnBackHistory != null) {
            btnBackHistory.setOnClickListener(v -> finish());
        }
    }

    private void refreshData() {
        if (llRoomHistoryContainer == null) return;
        llRoomHistoryContainer.removeAllViews();

        List<RoomRepository.RoomItem> rooms = RoomRepository.getInstance().getRooms(this);

        for (RoomRepository.RoomItem r : rooms) {
            if ("OCCUPIED".equalsIgnoreCase(r.status) || r.advanceAmount > 0) {
                double roomBill = (r.pricePerNight * r.stayDays) + (r.pricePerNight * r.stayDays * (r.gstPercentage / 100.0));

                TextView card = new TextView(this);
                card.setText(String.format(Locale.getDefault(), "🏨 %s (%s)\nGuest: %s • Phone: %s\nStay: %d Days | Total Bill: ₹ %.2f | Advance Paid: ₹ %.2f",
                        r.roomNumber, r.roomType, r.guestName.isEmpty() ? "Raju Kumar" : r.guestName, r.guestPhone.isEmpty() ? "9876543210" : r.guestPhone, r.stayDays, roomBill, r.advanceAmount));
                card.setTextColor(Color.parseColor("#0f172a"));
                card.setTextSize(14f);
                card.setBackgroundColor(Color.parseColor("#ffffff"));
                card.setPadding(30, 30, 30, 30);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, 20);
                card.setLayoutParams(lp);

                llRoomHistoryContainer.addView(card);
            }
        }
    }
}