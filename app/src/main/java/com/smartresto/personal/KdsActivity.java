package com.smartresto.personal;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class KdsActivity extends AppCompatActivity implements OrderRepository.OnOrderChangeListener {

    private ImageButton btnKdsBack;
    private TextView tvKdsShopSubtitle;
    private MaterialButton btnKdsSound;
    private TextView tvKdsCountTotal;
    private TextView tvKdsCountNew;
    private TextView tvKdsCountCooking;
    private TextView tvKdsCountReady;

    private ChipGroup kdsChipGroup;
    private Chip chipKdsAll;
    private Chip chipKdsDineIn;
    private Chip chipKdsParcel;
    private Chip chipKdsOnline;

    private RecyclerView rvKdsOrders;
    private LinearLayout llKdsEmpty;

    private KdsAdapter kdsAdapter;
    private List<OrderRepository.PosOrder> activeOrdersList = new ArrayList<>();
    private List<OrderRepository.PosOrder> filteredOrdersList = new ArrayList<>();

    private String filterOrderType = "ALL";
    private boolean soundEnabled = true;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (kdsAdapter != null) {
                kdsAdapter.notifyDataSetChanged();
            }
            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kds);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupListeners();
        setupRecyclerView();

        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String restoName = prefs.getString("restaurant_name", "Smart Restaurant");
        if (tvKdsShopSubtitle != null) {
            tvKdsShopSubtitle.setText(restoName + " • Live Kitchen Queue");
        }

        OrderRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        timerHandler.post(timerRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        timerHandler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        OrderRepository.getInstance().unregisterListener(this);
        timerHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onOrdersChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        btnKdsBack = findViewById(R.id.btnKdsBack);
        tvKdsShopSubtitle = findViewById(R.id.tvKdsShopSubtitle);
        btnKdsSound = findViewById(R.id.btnKdsSound);
        tvKdsCountTotal = findViewById(R.id.tvKdsCountTotal);
        tvKdsCountNew = findViewById(R.id.tvKdsCountNew);
        tvKdsCountCooking = findViewById(R.id.tvKdsCountCooking);
        tvKdsCountReady = findViewById(R.id.tvKdsCountReady);

        kdsChipGroup = findViewById(R.id.kdsChipGroup);
        chipKdsAll = findViewById(R.id.chipKdsAll);
        chipKdsDineIn = findViewById(R.id.chipKdsDineIn);
        chipKdsParcel = findViewById(R.id.chipKdsParcel);
        chipKdsOnline = findViewById(R.id.chipKdsOnline);

        rvKdsOrders = findViewById(R.id.rvKdsOrders);
        llKdsEmpty = findViewById(R.id.llKdsEmpty);
    }

    private void setupListeners() {
        if (btnKdsBack != null) {
            btnKdsBack.setOnClickListener(v -> finish());
        }

        if (btnKdsSound != null) {
            btnKdsSound.setOnClickListener(v -> {
                soundEnabled = !soundEnabled;
                btnKdsSound.setText(soundEnabled ? "Sound ON" : "Sound OFF");
                Toast.makeText(this, soundEnabled ? "Kitchen Alert Sound ON" : "Kitchen Alert Sound Muted", Toast.LENGTH_SHORT).show();
            });
        }

        if (kdsChipGroup != null) {
            kdsChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.contains(R.id.chipKdsDineIn)) {
                    filterOrderType = "DINE_IN";
                } else if (checkedIds.contains(R.id.chipKdsParcel)) {
                    filterOrderType = "PARCEL";
                } else if (checkedIds.contains(R.id.chipKdsOnline)) {
                    filterOrderType = "DELIVERY";
                } else {
                    filterOrderType = "ALL";
                }
                applyFilter();
            });
        }
    }

    private void setupRecyclerView() {
        kdsAdapter = new KdsAdapter(filteredOrdersList, order -> {
            String currentStatus = order.status != null ? order.status.toUpperCase() : "NEW";
            String nextStatus;
            if ("NEW".equals(currentStatus)) {
                nextStatus = "COOKING";
            } else if ("COOKING".equals(currentStatus) || "PREPARING".equals(currentStatus)) {
                nextStatus = "READY";
            } else {
                nextStatus = "COMPLETED";
            }

            OrderRepository.getInstance().updateOrderStatus(KdsActivity.this, order.orderId, nextStatus);
            com.smartresto.personal.network.LanSyncEngine.getInstance().broadcastKdsStatusChange(KdsActivity.this, order.orderId, nextStatus);
            Toast.makeText(KdsActivity.this, "Order " + order.kotNo + " -> " + nextStatus, Toast.LENGTH_SHORT).show();
        });

        int spanCount = getResources().getConfiguration().screenWidthDp >= 600 ? 2 : 1;
        rvKdsOrders.setLayoutManager(new GridLayoutManager(this, spanCount));
        rvKdsOrders.setAdapter(kdsAdapter);
    }

    private void refreshData() {
        activeOrdersList = OrderRepository.getInstance().getActiveKitchenOrders(this);
        updateCounters();
        applyFilter();
    }

    private void updateCounters() {
        int totalCount = activeOrdersList.size();
        int newCount = 0;
        int cookingCount = 0;
        int readyCount = 0;

        for (OrderRepository.PosOrder order : activeOrdersList) {
            String st = order.status != null ? order.status.toUpperCase() : "NEW";
            if ("NEW".equals(st)) {
                newCount++;
            } else if ("COOKING".equals(st) || "PREPARING".equals(st)) {
                cookingCount++;
            } else if ("READY".equals(st)) {
                readyCount++;
            }
        }

        if (tvKdsCountTotal != null) tvKdsCountTotal.setText(String.valueOf(totalCount));
        if (tvKdsCountNew != null) tvKdsCountNew.setText(String.valueOf(newCount));
        if (tvKdsCountCooking != null) tvKdsCountCooking.setText(String.valueOf(cookingCount));
        if (tvKdsCountReady != null) tvKdsCountReady.setText(String.valueOf(readyCount));
    }

    private void applyFilter() {
        filteredOrdersList.clear();
        for (OrderRepository.PosOrder order : activeOrdersList) {
            if ("ALL".equalsIgnoreCase(filterOrderType) || order.orderType.equalsIgnoreCase(filterOrderType)) {
                filteredOrdersList.add(order);
            }
        }

        if (kdsAdapter != null) {
            kdsAdapter.updateOrders(filteredOrdersList);
        }

        if (llKdsEmpty != null && rvKdsOrders != null) {
            if (filteredOrdersList.isEmpty()) {
                llKdsEmpty.setVisibility(View.VISIBLE);
                rvKdsOrders.setVisibility(View.GONE);
            } else {
                llKdsEmpty.setVisibility(View.GONE);
                rvKdsOrders.setVisibility(View.VISIBLE);
            }
        }
    }
}