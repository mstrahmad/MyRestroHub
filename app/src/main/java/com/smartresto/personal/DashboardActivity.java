package com.smartresto.personal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements OrderRepository.OnOrderChangeListener {

    private TextView tvShopNameHeader;
    private TextView tvTodaySale;
    private TextView tvTotalOrders;
    private TextView tvDineInSale;
    private TextView tvDineInCount;
    private TextView tvTakeAwaySale;
    private TextView tvTakeAwayCount;
    private TextView tvOnlineSale;
    private TextView tvOnlineCount;

    private LinearLayout btnActionDineIn;
    private LinearLayout btnActionTakeAway;
    private LinearLayout btnActionDelivery;

    private GridLayout llLiveActivityContainer;
    private LinearLayout llTopItemsContainer;
    private TextView tvNoLiveActivity;
    private TextView tvNoTrendingDashboard;
    private TextView btnSeeAllItems;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#2F67B7"));

        initViews();
        loadRestaurantInfo();
        loadDashboardData();
        setupListeners();

        com.smartresto.personal.network.LanSyncEngine.getInstance().initialize(this);
        OrderRepository.getInstance().registerListener(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        OrderRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onOrdersChanged() {
        runOnUiThread(this::loadDashboardData);
    }

    private void initViews() {
        tvShopNameHeader = findViewById(R.id.tvShopNameHeader);
        tvTodaySale = findViewById(R.id.tvTodaySale);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);

        tvDineInSale = findViewById(R.id.tvDineInSale);
        tvDineInCount = findViewById(R.id.tvDineInCount);
        tvTakeAwaySale = findViewById(R.id.tvTakeAwaySale);
        tvTakeAwayCount = findViewById(R.id.tvTakeAwayCount);
        tvOnlineSale = findViewById(R.id.tvOnlineSale);
        tvOnlineCount = findViewById(R.id.tvOnlineCount);

        btnActionDineIn = findViewById(R.id.btnActionDineIn);
        btnActionTakeAway = findViewById(R.id.btnActionTakeAway);
        btnActionDelivery = findViewById(R.id.btnActionDelivery);

        llLiveActivityContainer = findViewById(R.id.llLiveActivityContainer);
        llTopItemsContainer = findViewById(R.id.llTopItemsContainer);
        tvNoLiveActivity = findViewById(R.id.tvNoLiveActivity);
        tvNoTrendingDashboard = findViewById(R.id.tvNoTrendingDashboard);
        btnSeeAllItems = findViewById(R.id.btnSeeAllItems);
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void loadRestaurantInfo() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String name = prefs.getString("restaurant_name", "Smart Restaurant");
        if (tvShopNameHeader != null) {
            tvShopNameHeader.setText(name);
        }
    }

    private void loadDashboardData() {
        List<OrderRepository.PosOrder> activeOrders = OrderRepository.getInstance().getActiveKitchenOrders(this);
        List<OrderRepository.PosOrder> allOrders = OrderRepository.getInstance().getAllOrders(this);

        double totalSales = 14850.0;
        int totalOrderCount = 38 + allOrders.size();
        double dineInSales = 8400.0;
        int dineInCount = 20;
        double parcelSales = 4250.0;
        int parcelCount = 12;
        double onlineSales = 2200.0;
        int onlineCount = 6;

        for (OrderRepository.PosOrder order : allOrders) {
            totalSales += order.totalAmount;
            if ("PARCEL".equalsIgnoreCase(order.orderType)) {
                parcelSales += order.totalAmount;
                parcelCount++;
            } else if ("DELIVERY".equalsIgnoreCase(order.orderType)) {
                onlineSales += order.totalAmount;
                onlineCount++;
            } else {
                dineInSales += order.totalAmount;
                dineInCount++;
            }
        }

        tvTodaySale.setText(String.format(Locale.getDefault(), "₹ %.2f", totalSales));
        tvTotalOrders.setText(String.format(Locale.getDefault(), "%d Orders", totalOrderCount));

        tvDineInSale.setText(String.format(Locale.getDefault(), "₹ %.2f", dineInSales));
        tvDineInCount.setText(String.format(Locale.getDefault(), "%d Orders", dineInCount));

        tvTakeAwaySale.setText(String.format(Locale.getDefault(), "₹ %.2f", parcelSales));
        tvTakeAwayCount.setText(String.format(Locale.getDefault(), "%d Orders", parcelCount));

        tvOnlineSale.setText(String.format(Locale.getDefault(), "₹ %.2f", onlineSales));
        tvOnlineCount.setText(String.format(Locale.getDefault(), "%d Orders", onlineCount));

        populateLiveTables(activeOrders);
        populateBestsellers();
    }

    private void populateLiveTables(List<OrderRepository.PosOrder> activeOrders) {
        if (llLiveActivityContainer == null) return;

        llLiveActivityContainer.removeAllViews();

        List<MockRepository.LiveTableItem> tableItems = new ArrayList<>();
        if (activeOrders != null && !activeOrders.isEmpty()) {
            for (OrderRepository.PosOrder order : activeOrders) {
                String status = order.status != null ? order.status : "NEW";
                String colorHex = "#166534";
                String bgHex = "#dcfce7";
                if ("COOKING".equalsIgnoreCase(status) || "PREPARING".equalsIgnoreCase(status)) {
                    colorHex = "#1d4ed8";
                    bgHex = "#eff6ff";
                } else if ("READY".equalsIgnoreCase(status)) {
                    colorHex = "#854d0e";
                    bgHex = "#fef9c3";
                } else if ("NEW".equalsIgnoreCase(status)) {
                    colorHex = "#b45309";
                    bgHex = "#fffbeb";
                }

                int itemCount = order.items != null ? order.items.size() : 0;
                tableItems.add(new MockRepository.LiveTableItem(
                        order.tableKey,
                        status,
                        colorHex,
                        bgHex,
                        itemCount + " Items • " + order.orderType,
                        String.format(Locale.getDefault(), "₹ %.2f", order.totalAmount)
                ));
            }
        } else {
            tableItems.addAll(MockRepository.getLiveTables());
        }

        if (tableItems.isEmpty()) {
            if (tvNoLiveActivity != null) {
                llLiveActivityContainer.addView(tvNoLiveActivity);
            }
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (MockRepository.LiveTableItem item : tableItems) {
            View cardView = inflater.inflate(R.layout.item_live_table_card, llLiveActivityContainer, false);
            TextView tvName = cardView.findViewById(R.id.tvTableName);
            TextView tvStatus = cardView.findViewById(R.id.tvTableStatus);
            TextView tvItems = cardView.findViewById(R.id.tvTableItems);
            TextView tvAmount = cardView.findViewById(R.id.tvTableAmount);

            tvName.setText(item.tableName);
            tvStatus.setText(item.status);
            tvStatus.setTextColor(Color.parseColor(item.statusColorHex));

            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(Color.parseColor(item.statusBgHex));
            drawable.setCornerRadius(16);
            tvStatus.setBackground(drawable);

            tvItems.setText(item.itemsSummary);
            tvAmount.setText(item.amount);

            cardView.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, RestaurantPosActivity.class);
                intent.putExtra("TABLE_NAME", item.tableName);
                startActivity(intent);
            });

            llLiveActivityContainer.addView(cardView);
        }
    }

    private void populateBestsellers() {
        List<MockRepository.BestsellerItem> bestsellers = MockRepository.getBestsellers();
        if (llTopItemsContainer == null) return;

        llTopItemsContainer.removeAllViews();
        if (bestsellers.isEmpty()) {
            if (tvNoTrendingDashboard != null) {
                llTopItemsContainer.addView(tvNoTrendingDashboard);
            }
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (MockRepository.BestsellerItem item : bestsellers) {
            View itemView = inflater.inflate(R.layout.item_bestseller_card, llTopItemsContainer, false);
            TextView tvName = itemView.findViewById(R.id.tvItemName);
            TextView tvCount = itemView.findViewById(R.id.tvItemCount);
            TextView tvRevenue = itemView.findViewById(R.id.tvItemRevenue);

            tvName.setText(item.rankAndName);
            tvCount.setText(item.countSoldText);
            tvRevenue.setText(item.totalRevenue);

            itemView.setOnClickListener(v ->
                Toast.makeText(DashboardActivity.this, item.rankAndName + ": " + item.countSoldText, Toast.LENGTH_SHORT).show()
            );

            llTopItemsContainer.addView(itemView);
        }
    }

    private void setupListeners() {
        if (btnActionDineIn != null) {
            btnActionDineIn.setOnClickListener(v -> {
                Intent intent = new Intent(this, RestaurantPosActivity.class);
                intent.putExtra("ORDER_TYPE", "DINE_IN");
                startActivity(intent);
            });
        }
        if (btnActionTakeAway != null) {
            btnActionTakeAway.setOnClickListener(v -> {
                Intent intent = new Intent(this, RestaurantPosActivity.class);
                intent.putExtra("ORDER_TYPE", "PARCEL");
                startActivity(intent);
            });
        }
        if (btnActionDelivery != null) {
            btnActionDelivery.setOnClickListener(v -> {
                Intent intent = new Intent(this, RestaurantPosActivity.class);
                intent.putExtra("ORDER_TYPE", "DELIVERY");
                startActivity(intent);
            });
        }

        if (btnSeeAllItems != null) {
            btnSeeAllItems.setOnClickListener(v -> {
                Intent intent = new Intent(this, RestoMenuActivity.class);
                startActivity(intent);
            });
        }

        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_ledger) {
                    Intent intent = new Intent(this, KhataActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_billing) {
                    Intent intent = new Intent(this, RestaurantPosActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_menu_items) {
                    Intent intent = new Intent(this, RestoMenuActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_more) {
                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("SmartResto Hub 🚀")
                            .setItems(new String[]{
                                    "⚙️ Settings Hub",
                                    "📱 Digital Menu QR Standee",
                                    "📦 Inventory & Stock",
                                    "📥 Purchase Entry",
                                    "📊 Restaurant Analytics",
                                    "🧾 Bill History",
                                    "📄 GST & Reports Center",
                                    "🏰 Banquet & Event Bookings",
                                    "🧮 GSTR-1 Tax Report",
                                    "👥 Staff Management",
                                    "🏨 Room & Table Management",
                                    "💵 Cashbook Register",
                                    "▶ Video Tutorials & Manuals",
                                    "📜 Privacy Policy & Terms"
                            }, (dialog, which) -> {
                                if (which == 0) startActivity(new Intent(this, SettingsHubActivity.class));
                                else if (which == 1) startActivity(new Intent(this, MenuQrActivity.class));
                                else if (which == 2) startActivity(new Intent(this, InventorySettingsActivity.class));
                                else if (which == 3) startActivity(new Intent(this, PurchaseEntryActivity.class));
                                else if (which == 4) startActivity(new Intent(this, AnalyticsActivity.class));
                                else if (which == 5) startActivity(new Intent(this, BillHistoryActivity.class));
                                else if (which == 6) startActivity(new Intent(this, RestaurantReportsActivity.class));
                                else if (which == 7) startActivity(new Intent(this, EventManagementActivity.class));
                                else if (which == 8) startActivity(new Intent(this, GstReportActivity.class));
                                else if (which == 9) startActivity(new Intent(this, StaffActivity.class));
                                else if (which == 10) startActivity(new Intent(this, RoomManagementActivity.class));
                                else if (which == 11) startActivity(new Intent(this, CashbookActivity.class));
                                else if (which == 12) startActivity(new Intent(this, TutorialsActivity.class));
                                else if (which == 13) startActivity(new Intent(this, WebPolicyActivity.class));
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                    return true;
                }
                return false;
            });
        }
    }
}