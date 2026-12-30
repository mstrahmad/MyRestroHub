package com.smartresto.personal;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;

public class EventManagementActivity extends AppCompatActivity implements RoomRepository.OnRoomChangeListener {

    private ImageButton btnBackEvent;
    private LinearLayout llEventListContainer;
    private FloatingActionButton fabAddEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_management);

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
        btnBackEvent = findViewById(R.id.btnBackEvent);
        llEventListContainer = findViewById(R.id.llEventListContainer);
        fabAddEvent = findViewById(R.id.fabAddEvent);
    }

    private void setupListeners() {
        if (btnBackEvent != null) {
            btnBackEvent.setOnClickListener(v -> finish());
        }

        if (fabAddEvent != null) {
            fabAddEvent.setOnClickListener(v -> showAddEventDialog());
        }
    }

    private void refreshData() {
        if (llEventListContainer == null) return;
        llEventListContainer.removeAllViews();

        List<RoomRepository.EventItem> events = RoomRepository.getInstance().getEvents(this);

        for (RoomRepository.EventItem ev : events) {
            TextView card = new TextView(this);
            card.setText(String.format(Locale.getDefault(), "🏰 %s\nCustomer: %s • Phone: %s\nDate: %s • Guests: %d\nPackage: ₹ %.2f | Advance Paid: ₹ %.2f",
                    ev.eventName, ev.customerName, ev.customerPhone, ev.eventDate, ev.guestCount, ev.totalAmount, ev.advancePaid));
            card.setTextColor(Color.parseColor("#0f172a"));
            card.setTextSize(14f);
            card.setBackgroundColor(Color.parseColor("#ffffff"));
            card.setPadding(30, 30, 30, 30);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 20);
            card.setLayoutParams(lp);

            llEventListContainer.addView(card);
        }
    }

    private void showAddEventDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Banquet Event Booking 🏰");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        EditText etName = new EditText(this); etName.setHint("Event Name (e.g. Wedding Reception)"); layout.addView(etName);
        EditText etCust = new EditText(this); etCust.setHint("Customer Name"); layout.addView(etCust);
        EditText etPhone = new EditText(this); etPhone.setHint("Phone Number"); etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE); layout.addView(etPhone);
        EditText etDate = new EditText(this); etDate.setHint("Event Date (yyyy-MM-dd)"); layout.addView(etDate);
        EditText etGuests = new EditText(this); etGuests.setHint("Expected Guests"); etGuests.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); layout.addView(etGuests);
        EditText etAmount = new EditText(this); etAmount.setHint("Total Package Amount (₹)"); etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL); layout.addView(etAmount);

        builder.setView(layout);
        builder.setPositiveButton("Save Booking", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String cust = etCust.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String guestsStr = etGuests.getText().toString().trim();
            String amtStr = etAmount.getText().toString().trim();

            if (name.isEmpty()) return;

            int guests = 100;
            double amt = 25000.0;
            try { guests = Integer.parseInt(guestsStr); } catch (Exception unused) {}
            try { amt = Double.parseDouble(amtStr); } catch (Exception unused) {}

            RoomRepository.EventItem event = new RoomRepository.EventItem(null, name, cust, phone, date.isEmpty() ? "2026-10-15" : date, guests, amt, 5000.0);
            RoomRepository.getInstance().addEvent(this, event);

            Toast.makeText(this, "Event Booking Saved!", Toast.LENGTH_SHORT).show();
            refreshData();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}